package cn.c2p.mes.module.infra.service.config;

import cn.hutool.core.util.StrUtil;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.module.infra.dal.dataobject.config.ConfigAuditLogDO;
import cn.c2p.mes.module.infra.dal.dataobject.config.ConfigDO;
import cn.c2p.mes.module.infra.dal.dataobject.config.ConfigVersionDO;
import cn.c2p.mes.module.infra.dal.mysql.config.ConfigAuditLogMapper;
import cn.c2p.mes.module.infra.dal.mysql.config.ConfigMapper;
import cn.c2p.mes.module.infra.dal.mysql.config.ConfigVersionMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 参数配置增强服务实现类
 *
 * @author lyk
 */
@Service
@Slf4j
public class ConfigEnhancedServiceImpl implements ConfigEnhancedService {

    private static final String CONFIG_CACHE_PREFIX = "config:";
    private static final long CONFIG_CACHE_EXPIRE_HOURS = 24;

    @Resource
    private ConfigMapper configMapper;

    @Resource
    private ConfigVersionMapper configVersionMapper;

    @Resource
    private ConfigAuditLogMapper configAuditLogMapper;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createConfigWithVersion(ConfigDO config, String description,
                                        Long operatorId, String operatorName, String operatorIp) {
        // 插入配置
        configMapper.insert(config);

        // 生成版本号
        String version = generateVersion();

        // 创建版本记录
        ConfigVersionDO versionDO = new ConfigVersionDO();
        versionDO.setConfigId(config.getId());
        versionDO.setConfigKey(config.getConfigKey());
        versionDO.setValue(config.getValue());
        versionDO.setVersion(version);
        versionDO.setDescription(description);
        versionDO.setIsCurrent(true);
        versionDO.setCreatorId(operatorId);
        versionDO.setCreatorName(operatorName);
        configVersionMapper.insert(versionDO);

        // 更新配置的当前版本号
        config.setCurrentVersion(version);
        configMapper.updateById(config);

        // 记录审计日志
        recordAuditLog(config.getId(), config.getConfigKey(), "CREATE", null, config.getValue(),
                operatorId, operatorName, operatorIp, description, version);

        // 如果支持热更新，更新Redis缓存
        if (Boolean.TRUE.equals(config.getHotReload())) {
            hotReloadConfig(config.getConfigKey(), config.getValue());
        }

        // 发布配置变更事件
        publishConfigChangeEvent(config.getConfigKey(), config.getValue(), "CREATE");

        return config.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateConfigWithVersion(ConfigDO config, String oldValue, String description,
                                         Long operatorId, String operatorName, String operatorIp) {
        // 更新配置
        configMapper.updateById(config);

        // 将旧版本标记为非当前版本
        ConfigVersionDO oldVersion = configVersionMapper.selectCurrentVersion(config.getId());
        if (oldVersion != null) {
            oldVersion.setIsCurrent(false);
            configVersionMapper.updateById(oldVersion);
        }

        // 生成新版本号
        String version = generateVersion();

        // 创建新版本记录
        ConfigVersionDO versionDO = new ConfigVersionDO();
        versionDO.setConfigId(config.getId());
        versionDO.setConfigKey(config.getConfigKey());
        versionDO.setValue(config.getValue());
        versionDO.setVersion(version);
        versionDO.setDescription(description);
        versionDO.setIsCurrent(true);
        versionDO.setCreatorId(operatorId);
        versionDO.setCreatorName(operatorName);
        configVersionMapper.insert(versionDO);

        // 更新配置的当前版本号
        config.setCurrentVersion(version);
        configMapper.updateById(config);

        // 记录审计日志
        recordAuditLog(config.getId(), config.getConfigKey(), "UPDATE", oldValue, config.getValue(),
                operatorId, operatorName, operatorIp, description, version);

        // 如果支持热更新，更新Redis缓存
        if (Boolean.TRUE.equals(config.getHotReload())) {
            hotReloadConfig(config.getConfigKey(), config.getValue());
        }

        // 发布配置变更事件
        publishConfigChangeEvent(config.getConfigKey(), config.getValue(), "UPDATE");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rollbackConfig(Long configId, String version,
                                Long operatorId, String operatorName, String operatorIp) {
        // 获取要回滚的版本
        ConfigVersionDO targetVersion = configVersionMapper.selectByConfigIdAndVersion(configId, version);
        if (targetVersion == null) {
            throw new IllegalArgumentException("版本不存在: " + version);
        }

        // 获取当前配置
        ConfigDO config = configMapper.selectById(configId);
        if (config == null) {
            throw new IllegalArgumentException("配置不存在: " + configId);
        }

        String oldValue = config.getValue();

        // 将旧版本标记为非当前版本
        ConfigVersionDO oldVersion = configVersionMapper.selectCurrentVersion(configId);
        if (oldVersion != null) {
            oldVersion.setIsCurrent(false);
            configVersionMapper.updateById(oldVersion);
        }

        // 将目标版本标记为当前版本
        targetVersion.setIsCurrent(true);
        targetVersion.setCreatorId(operatorId);
        targetVersion.setCreatorName(operatorName);
        configVersionMapper.updateById(targetVersion);

        // 更新配置值
        config.setValue(targetVersion.getValue());
        config.setCurrentVersion(version);
        configMapper.updateById(config);

        // 记录审计日志
        recordAuditLog(configId, config.getConfigKey(), "ROLLBACK", oldValue, targetVersion.getValue(),
                operatorId, operatorName, operatorIp, "回滚到版本: " + version, version);

        // 如果支持热更新，更新Redis缓存
        if (Boolean.TRUE.equals(config.getHotReload())) {
            hotReloadConfig(config.getConfigKey(), targetVersion.getValue());
        }

        // 发布配置变更事件
        publishConfigChangeEvent(config.getConfigKey(), targetVersion.getValue(), "ROLLBACK");
    }

    @Override
    public List<ConfigVersionDO> getConfigVersions(Long configId) {
        return configVersionMapper.selectByConfigId(configId);
    }

    @Override
    public PageResult<ConfigAuditLogDO> getConfigAuditLogs(Long configId, String operationType,
                                                             LocalDateTime startTime, LocalDateTime endTime,
                                                             int pageNo, int pageSize) {
        return configAuditLogMapper.selectPage(configId, operationType, startTime, endTime, pageNo, pageSize);
    }

    @Override
    public void hotReloadConfig(String configKey, String configValue) {
        String cacheKey = CONFIG_CACHE_PREFIX + configKey;
        stringRedisTemplate.opsForValue().set(cacheKey, configValue, CONFIG_CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
        log.info("配置热更新成功: key={}, value={}", configKey, configValue);
    }

    @Override
    public void batchHotReloadConfig(List<ConfigDO> configs) {
        for (ConfigDO config : configs) {
            if (Boolean.TRUE.equals(config.getHotReload())) {
                hotReloadConfig(config.getConfigKey(), config.getValue());
            }
        }
    }

    @Override
    public List<ConfigDO> getConfigsByGroup(String groupCode) {
        return configMapper.selectList("group_code", groupCode);
    }

    @Override
    public boolean hasPermission(ConfigDO config, List<String> userPermissions) {
        if (config == null) {
            return false;
        }

        // 如果配置没有设置权限，则允许访问
        if (StrUtil.isBlank(config.getPermissions())) {
            return true;
        }

        // 如果用户没有权限，则不允许访问
        if (userPermissions == null || userPermissions.isEmpty()) {
            return false;
        }

        // 检查用户权限是否包含配置要求的权限
        List<String> requiredPermissions = Arrays.asList(config.getPermissions().split(","));
        return userPermissions.stream().anyMatch(requiredPermissions::contains);
    }

    /**
     * 生成版本号
     */
    private String generateVersion() {
        return "v" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    /**
     * 记录审计日志
     */
    private void recordAuditLog(Long configId, String configKey, String operationType,
                                 String oldValue, String newValue,
                                 Long operatorId, String operatorName, String operatorIp,
                                 String description, String version) {
        ConfigAuditLogDO auditLog = new ConfigAuditLogDO();
        auditLog.setConfigId(configId);
        auditLog.setConfigKey(configKey);
        auditLog.setOperationType(operationType);
        auditLog.setOldValue(oldValue);
        auditLog.setNewValue(newValue);
        auditLog.setOperatorId(operatorId);
        auditLog.setOperatorName(operatorName);
        auditLog.setOperatorIp(operatorIp);
        auditLog.setDescription(description);
        auditLog.setVersion(version);
        configAuditLogMapper.insert(auditLog);
    }

    /**
     * 发布配置变更事件
     */
    private void publishConfigChangeEvent(String configKey, String configValue, String operationType) {
        // 这里可以发布Spring事件，供其他模块监听
        log.debug("发布配置变更事件: key={}, value={}, operation={}", configKey, configValue, operationType);
    }

}
