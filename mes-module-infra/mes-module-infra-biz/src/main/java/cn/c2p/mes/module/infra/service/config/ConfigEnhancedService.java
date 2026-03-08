package cn.c2p.mes.module.infra.service.config;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.module.infra.dal.dataobject.config.ConfigAuditLogDO;
import cn.c2p.mes.module.infra.dal.dataobject.config.ConfigDO;
import cn.c2p.mes.module.infra.dal.dataobject.config.ConfigVersionDO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 参数配置增强服务接口
 * 提供版本管理、审计日志、热更新等功能
 *
 * @author lyk
 */
public interface ConfigEnhancedService {

    /**
     * 创建配置并记录版本
     *
     * @param config 配置对象
     * @param description 版本描述
     * @param operatorId 操作人ID
     * @param operatorName 操作人名称
     * @param operatorIp 操作人IP
     * @return 配置ID
     */
    Long createConfigWithVersion(ConfigDO config, String description, 
                                 Long operatorId, String operatorName, String operatorIp);

    /**
     * 更新配置并记录版本
     *
     * @param config 配置对象
     * @param oldValue 旧值
     * @param description 版本描述
     * @param operatorId 操作人ID
     * @param operatorName 操作人名称
     * @param operatorIp 操作人IP
     */
    void updateConfigWithVersion(ConfigDO config, String oldValue, String description,
                                  Long operatorId, String operatorName, String operatorIp);

    /**
     * 回滚配置到指定版本
     *
     * @param configId 配置ID
     * @param version 版本号
     * @param operatorId 操作人ID
     * @param operatorName 操作人名称
     * @param operatorIp 操作人IP
     */
    void rollbackConfig(Long configId, String version, 
                        Long operatorId, String operatorName, String operatorIp);

    /**
     * 获取配置的版本列表
     *
     * @param configId 配置ID
     * @return 版本列表
     */
    List<ConfigVersionDO> getConfigVersions(Long configId);

    /**
     * 获取配置的审计日志
     *
     * @param configId 配置ID
     * @param operationType 操作类型
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param pageNo 页码
     * @param pageSize 页大小
     * @return 审计日志分页
     */
    PageResult<ConfigAuditLogDO> getConfigAuditLogs(Long configId, String operationType,
                                                      LocalDateTime startTime, LocalDateTime endTime,
                                                      int pageNo, int pageSize);

    /**
     * 热更新配置（更新Redis缓存）
     *
     * @param configKey 配置键
     * @param configValue 配置值
     */
    void hotReloadConfig(String configKey, String configValue);

    /**
     * 批量热更新配置
     *
     * @param configs 配置列表
     */
    void batchHotReloadConfig(List<ConfigDO> configs);

    /**
     * 根据分组获取配置列表
     *
     * @param groupCode 分组代码
     * @return 配置列表
     */
    List<ConfigDO> getConfigsByGroup(String groupCode);

    /**
     * 检查用户是否有权限访问配置
     *
     * @param config 配置对象
     * @param userPermissions 用户权限列表
     * @return 是否有权限
     */
    boolean hasPermission(ConfigDO config, List<String> userPermissions);

}
