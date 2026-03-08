package cn.c2p.mes.module.infra.service.file;

import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.util.IdUtil;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.util.json.JsonUtils;
import cn.c2p.mes.framework.common.util.validation.ValidationUtils;
import cn.c2p.mes.module.infra.framework.file.core.client.FileClient;
import cn.c2p.mes.module.infra.framework.file.core.client.FileClientConfig;
import cn.c2p.mes.module.infra.framework.file.core.client.FileClientFactory;
import cn.c2p.mes.module.infra.framework.file.core.enums.FileStorageEnum;
import cn.c2p.mes.module.infra.controller.admin.file.vo.config.FileConfigPageReqVO;
import cn.c2p.mes.module.infra.controller.admin.file.vo.config.FileConfigSaveReqVO;
import cn.c2p.mes.module.infra.convert.file.FileConfigConvert;
import cn.c2p.mes.module.infra.dal.dataobject.file.FileConfigDO;
import cn.c2p.mes.module.infra.dal.mysql.file.FileConfigMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import jakarta.validation.Validator;

import java.time.Duration;
import java.util.Map;
import java.util.Objects;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.framework.common.util.cache.CacheUtils.buildAsyncReloadingCache;
import static cn.c2p.mes.module.infra.enums.ErrorCodeConstants.FILE_CONFIG_DELETE_FAIL_MASTER;
import static cn.c2p.mes.module.infra.enums.ErrorCodeConstants.FILE_CONFIG_NOT_EXISTS;

/**
 * 文件配置 Service 实现类
 *
 * @author lyk
 */
@Service
@Validated
@Slf4j
public class FileConfigServiceImpl implements FileConfigService {

    private static final Long CACHE_MASTER_ID = 0L;

    /**
     * {@link FileClient} 缓存，通过它异步刷新 fileClientFactory
     */
    @Getter
    private final LoadingCache<Long, FileClient> clientCache = buildAsyncReloadingCache(Duration.ofSeconds(10L),
            new CacheLoader<Long, FileClient>() {

                @Override
                public FileClient load(Long id) {
                    FileConfigDO config = Objects.equals(CACHE_MASTER_ID, id) ?
                            fileConfigMapper.selectByMaster() : fileConfigMapper.selectById(id);
                    if (config != null) {
                        fileClientFactory.createOrUpdateFileClient(config.getId(), config.getStorage(), config.getConfig());
                    }
                    return fileClientFactory.getFileClient(null == config ? id : config.getId());
                }

            });

    @Resource
    private FileClientFactory fileClientFactory;

    @Resource
    private FileConfigMapper fileConfigMapper;

    @Resource
    private Validator validator;

    @Override
    public Long createFileConfig(FileConfigSaveReqVO createReqVO) {
        FileConfigDO fileConfig = FileConfigConvert.INSTANCE.convert(createReqVO)
                .setConfig(parseClientConfig(createReqVO.getStorage(), createReqVO.getConfig()))
                .setMaster(false); // 默认非 master
        fileConfigMapper.insert(fileConfig);
        return fileConfig.getId();
    }

    @Override
    public void updateFileConfig(FileConfigSaveReqVO updateReqVO) {
        // 校验存在
        FileConfigDO config = validateFileConfigExists(updateReqVO.getId());
        // 更新
        FileConfigDO updateObj = FileConfigConvert.INSTANCE.convert(updateReqVO)
                .setConfig(parseClientConfig(config.getStorage(), updateReqVO.getConfig()));
        fileConfigMapper.updateById(updateObj);

        // 清空缓存
        clearCache(config.getId(), null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFileConfigMaster(Long id) {
        // 校验存在
        validateFileConfigExists(id);
        // 更新其它为非 master
        fileConfigMapper.updateBatch(new FileConfigDO().setMaster(false));
        // 更新
        fileConfigMapper.updateById(new FileConfigDO().setId(id).setMaster(true));

        // 清空缓存
        clearCache(null, true);
    }

    private FileClientConfig parseClientConfig(Integer storage, Map<String, Object> config) {
        // 获取配置类
        Class<? extends FileClientConfig> configClass = FileStorageEnum.getByStorage(storage)
                .getConfigClass();
        FileClientConfig clientConfig = JsonUtils.parseObject2(JsonUtils.toJsonString(config), configClass);
        // 参数校验
        ValidationUtils.validate(validator, clientConfig);
        // 设置参数
        return clientConfig;
    }

    @Override
    public void deleteFileConfig(Long id) {
        // 校验存在
        FileConfigDO config = validateFileConfigExists(id);
        if (Boolean.TRUE.equals(config.getMaster())) {
            throw exception(FILE_CONFIG_DELETE_FAIL_MASTER);
        }
        // 删除
        fileConfigMapper.deleteById(id);

        // 清空缓存
        clearCache(id, null);
    }

    /**
     * 清空指定文件配置
     *
     * @param id     配置编号
     * @param master 是否主配置
     */
    private void clearCache(Long id, Boolean master) {
        if (id != null) {
            clientCache.invalidate(id);
        }
        if (Boolean.TRUE.equals(master)) {
            clientCache.invalidate(CACHE_MASTER_ID);
        }
    }

    private FileConfigDO validateFileConfigExists(Long id) {
        FileConfigDO config = fileConfigMapper.selectById(id);
        if (config == null) {
            throw exception(FILE_CONFIG_NOT_EXISTS);
        }
        return config;
    }

    @Override
    public FileConfigDO getFileConfig(Long id) {
        return fileConfigMapper.selectById(id);
    }

    @Override
    public PageResult<FileConfigDO> getFileConfigPage(FileConfigPageReqVO pageReqVO) {
        return fileConfigMapper.selectPage(pageReqVO);
    }

    @Override
    public String testFileConfig(Long id) throws Exception {
        // 校验存在
        validateFileConfigExists(id);
        // 上传文件
        byte[] content = ResourceUtil.readBytes("file/erweima.jpg");
        return getFileClient(id).upload(content, IdUtil.fastSimpleUUID() + ".jpg", "image/jpeg");
    }

    @Override
    public FileClient getFileClient(Long id) {
        return clientCache.getUnchecked(id);
    }

    @Override
    public FileClient getMasterFileClient() {
        return clientCache.getUnchecked(CACHE_MASTER_ID);
    }

    @Override
    public FileClient getFileClientByStorage(Integer storage) {
        if (storage == null) {
            log.debug("存储类型为空，使用主文件客户端");
            return getMasterFileClient();
        }

        try {
            // 查询指定存储类型的配置（优先选择启用的配置）
            FileConfigDO config = fileConfigMapper.selectOne(
                    new LambdaQueryWrapper<FileConfigDO>()
                            .eq(FileConfigDO::getStorage, storage)
                            .eq(FileConfigDO::getDeleted, false)
                            .orderByDesc(FileConfigDO::getMaster) // 优先选择主配置
                            .orderByDesc(FileConfigDO::getCreateTime) // 然后按创建时间降序
                            .last("limit 1")
            );

            if (config != null) {
                log.debug("找到存储类型 {} 的配置，配置ID: {}", storage, config.getId());
                return getFileClient(config.getId());
            } else {
                log.warn("未找到存储类型 {} 的配置，使用主文件客户端", storage);
                return getMasterFileClient();
            }
        } catch (Exception e) {
            log.error("根据存储类型 {} 获取文件客户端失败，使用主文件客户端", storage, e);
            return getMasterFileClient();
        }
    }

    @Override
    public FileClient getFileClientWithStrategy(Long configId, Integer storage, Boolean useMaster) {
        // 如果强制使用主配置
        if (Boolean.TRUE.equals(useMaster)) {
            log.debug("强制使用主文件客户端");
            return getMasterFileClient();
        }

        // 如果指定了配置ID，优先使用配置ID
        if (configId != null) {
            try {
                // 验证配置是否存在
                FileConfigDO config = fileConfigMapper.selectById(configId);
                if (config != null && !Boolean.TRUE.equals(config.getDeleted())) {
                    log.debug("使用指定配置ID {} 的文件客户端", configId);
                    return getFileClient(configId);
                } else {
                    log.warn("配置ID {} 不存在或已删除，尝试其他策略", configId);
                }
            } catch (Exception e) {
                log.error("根据配置ID {} 获取文件客户端失败，尝试其他策略", configId, e);
            }
        }

        // 如果指定了存储类型，使用存储类型策略
        if (storage != null) {
            log.debug("使用存储类型 {} 策略获取文件客户端", storage);
            return getFileClientByStorage(storage);
        }

        // 默认使用主文件客户端
        log.debug("使用默认策略：主文件客户端");
        return getMasterFileClient();
    }

    /**
     * 根据业务场景获取合适的文件客户端
     * 这是一个便捷方法，可以根据不同业务场景返回不同的客户端
     *
     * @param scene 业务场景标识
     * @return 文件客户端
     */
    public FileClient getFileClientByScene(String scene) {
        if (scene == null) {
            return getMasterFileClient();
        }

        // 根据业务场景选择不同的存储策略
        switch (scene.toLowerCase()) {
            case "receipt":
            case "bank_receipt":
                // 银行回单使用特定的存储配置（如果有的话）
                return getFileClientByStorage(FileStorageEnum.SFTP.getStorage());

            case "policy":
            case "document":
                // 保单文档使用另一种存储配置
                return getFileClientByStorage(FileStorageEnum.S3.getStorage());

            case "temp":
            case "temporary":
                // 临时文件使用本地存储
                return getFileClientByStorage(FileStorageEnum.LOCAL.getStorage());

            default:
                // 默认使用主配置
                return getMasterFileClient();
        }
    }
}
