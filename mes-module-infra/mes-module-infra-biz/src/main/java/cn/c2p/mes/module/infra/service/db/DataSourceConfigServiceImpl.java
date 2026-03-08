package cn.c2p.mes.module.infra.service.db;

import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.framework.mybatis.core.util.JdbcUtils;
import cn.c2p.mes.module.infra.controller.admin.db.vo.DataSourceConfigSaveReqVO;
import cn.c2p.mes.module.infra.controller.admin.db.vo.DataSourceMonitorRespVO;
import cn.c2p.mes.module.infra.dal.dataobject.db.DataSourceConfigDO;
import cn.c2p.mes.module.infra.dal.mysql.db.DataSourceConfigMapper;
import cn.c2p.mes.module.infra.enums.DataSourceTypeEnum;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.dynamic.datasource.creator.DataSourceProperty;
import com.baomidou.dynamic.datasource.spring.boot.autoconfigure.DynamicDataSourceProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import java.net.HttpURLConnection;
import java.net.URL;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.infra.enums.ErrorCodeConstants.DATA_SOURCE_CONFIG_NOT_EXISTS;
import static cn.c2p.mes.module.infra.enums.ErrorCodeConstants.DATA_SOURCE_CONFIG_NOT_OK;

/**
 * 数据源配置 Service 实现类
 *
 * @author lyk
 */
@Service
@Validated
@Slf4j
public class DataSourceConfigServiceImpl implements DataSourceConfigService {

    @Resource
    private DataSourceConfigMapper dataSourceConfigMapper;

    @Resource
    private DynamicDataSourceProperties dynamicDataSourceProperties;

    @Override
    public Long createDataSourceConfig(DataSourceConfigSaveReqVO createReqVO) {
        // 校验数据源类型
        DataSourceTypeEnum typeEnum = DataSourceTypeEnum.valueOf(createReqVO.getType());
        if (typeEnum == null) {
            throw new IllegalArgumentException("不支持的数据源类型: " + createReqVO.getType());
        }

        DataSourceConfigDO config = BeanUtils.toBean(createReqVO, DataSourceConfigDO.class);
        
        // 根据不同类型进行验证
        validateDataSourceConfig(config, typeEnum);

        // 插入
        dataSourceConfigMapper.insert(config);
        // 返回
        return config.getId();
    }

    @Override
    public void updateDataSourceConfig(DataSourceConfigSaveReqVO updateReqVO) {
        // 校验存在
        validateDataSourceConfigExists(updateReqVO.getId());
        
        // 校验数据源类型
        DataSourceTypeEnum typeEnum = DataSourceTypeEnum.valueOf(updateReqVO.getType());
        if (typeEnum == null) {
            throw new IllegalArgumentException("不支持的数据源类型: " + updateReqVO.getType());
        }

        DataSourceConfigDO updateObj = BeanUtils.toBean(updateReqVO, DataSourceConfigDO.class);
        
        // 根据不同类型进行验证
        validateDataSourceConfig(updateObj, typeEnum);

        // 更新
        dataSourceConfigMapper.updateById(updateObj);
    }

    @Override
    public void deleteDataSourceConfig(Long id) {
        // 校验存在
        validateDataSourceConfigExists(id);
        // 删除
        dataSourceConfigMapper.deleteById(id);
    }

    private void validateDataSourceConfigExists(Long id) {
        if (dataSourceConfigMapper.selectById(id) == null) {
            throw exception(DATA_SOURCE_CONFIG_NOT_EXISTS);
        }
    }

    @Override
    public DataSourceConfigDO getDataSourceConfig(Long id) {
        // 如果 id 为 0，默认为 master 的数据源
        if (Objects.equals(id, DataSourceConfigDO.ID_MASTER)) {
            return buildMasterDataSourceConfig();
        }
        // 从 DB 中读取
        return dataSourceConfigMapper.selectById(id);
    }

    @Override
    public List<DataSourceConfigDO> getDataSourceConfigList() {
        List<DataSourceConfigDO> result = dataSourceConfigMapper.selectList();
        // 补充 master 数据源
        result.add(0, buildMasterDataSourceConfig());
        return result;
    }

    /**
     * 根据数据源类型验证配置
     */
    private void validateDataSourceConfig(DataSourceConfigDO config, DataSourceTypeEnum typeEnum) {
        switch (typeEnum) {
            case DATABASE:
                // 数据库类型：验证URL、用户名、密码
                if (config.getUrl() == null || config.getUrl().isEmpty()) {
                    throw new IllegalArgumentException("数据库类型数据源必须配置连接URL");
                }
                if (config.getUsername() == null || config.getUsername().isEmpty()) {
                    throw new IllegalArgumentException("数据库类型数据源必须配置用户名");
                }
                if (config.getPassword() == null) {
                    throw new IllegalArgumentException("数据库类型数据源必须配置密码");
                }
                // 测试数据库连接
                boolean success = JdbcUtils.isConnectionOK(config.getUrl(), config.getUsername(), config.getPassword());
                if (!success) {
                    throw exception(DATA_SOURCE_CONFIG_NOT_OK);
                }
                break;
            case API:
                // API类型：验证配置信息中的baseUrl
                if (config.getConfig() == null || config.getConfig().isEmpty()) {
                    throw new IllegalArgumentException("API类型数据源必须配置config信息（包含baseUrl）");
                }
                try {
                    JSONObject configJson = JSON.parseObject(config.getConfig());
                    String baseUrl = configJson.getString("baseUrl");
                    if (baseUrl == null || baseUrl.isEmpty()) {
                        throw new IllegalArgumentException("API类型数据源config中必须包含baseUrl");
                    }
                    // 可选：测试API连接
                    // validateApiConnection(baseUrl);
                } catch (Exception e) {
                    if (e instanceof IllegalArgumentException) {
                        throw e;
                    }
                    throw new IllegalArgumentException("API类型数据源config格式错误: " + e.getMessage());
                }
                break;
            case FILE:
                // 文件类型：验证配置信息中的path或fileType
                if (config.getConfig() == null || config.getConfig().isEmpty()) {
                    throw new IllegalArgumentException("文件类型数据源必须配置config信息（包含path或fileType）");
                }
                try {
                    JSONObject configJson = JSON.parseObject(config.getConfig());
                    String path = configJson.getString("path");
                    String fileType = configJson.getString("fileType");
                    if ((path == null || path.isEmpty()) && (fileType == null || fileType.isEmpty())) {
                        throw new IllegalArgumentException("文件类型数据源config中必须包含path或fileType");
                    }
                } catch (Exception e) {
                    if (e instanceof IllegalArgumentException) {
                        throw e;
                    }
                    throw new IllegalArgumentException("文件类型数据源config格式错误: " + e.getMessage());
                }
                break;
            case FTP:
            case KAFKA:
            case MQ:
                // FTP、Kafka、MQ类型：验证配置信息
                if (config.getConfig() == null || config.getConfig().isEmpty()) {
                    throw new IllegalArgumentException(typeEnum.getName() + "类型数据源必须配置config信息");
                }
                try {
                    JSON.parseObject(config.getConfig()); // 验证JSON格式
                } catch (Exception e) {
                    throw new IllegalArgumentException(typeEnum.getName() + "类型数据源config格式错误: " + e.getMessage());
                }
                break;
            default:
                throw new IllegalArgumentException("不支持的数据源类型: " + typeEnum.getName());
        }
    }

    /**
     * 验证API连接（可选）
     */
    private void validateApiConnection(String baseUrl) {
        try {
            URL url = new URL(baseUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            int responseCode = connection.getResponseCode();
            if (responseCode < 200 || responseCode >= 400) {
                log.warn("API连接测试返回非成功状态码: {}", responseCode);
            }
        } catch (Exception e) {
            log.warn("API连接测试失败: {}", e.getMessage());
            // 不抛出异常，仅记录警告
        }
    }

    /**
     * 验证数据库连接（保留原方法用于兼容）
     */
    private void validateConnectionOK(DataSourceConfigDO config) {
        DataSourceTypeEnum typeEnum = DataSourceTypeEnum.valueOf(config.getType());
        if (typeEnum == null || typeEnum != DataSourceTypeEnum.DATABASE) {
            return; // 非数据库类型不验证
        }
        boolean success = JdbcUtils.isConnectionOK(config.getUrl(), config.getUsername(), config.getPassword());
        if (!success) {
            throw exception(DATA_SOURCE_CONFIG_NOT_OK);
        }
    }

    private DataSourceConfigDO buildMasterDataSourceConfig() {
        String primary = dynamicDataSourceProperties.getPrimary();
        DataSourceProperty dataSourceProperty = dynamicDataSourceProperties.getDatasource().get(primary);
        return new DataSourceConfigDO().setId(DataSourceConfigDO.ID_MASTER).setName(primary)
                .setUrl(dataSourceProperty.getUrl())
                .setUsername(dataSourceProperty.getUsername())
                .setPassword(dataSourceProperty.getPassword());
    }

    @Override
    public DataSourceMonitorRespVO checkDataSourceStatus(Long id) {
        DataSourceConfigDO config = getDataSourceConfig(id);
        if (config == null) {
            throw exception(DATA_SOURCE_CONFIG_NOT_EXISTS);
        }

        DataSourceMonitorRespVO monitor = new DataSourceMonitorRespVO();
        monitor.setId(config.getId());
        monitor.setName(config.getName());
        monitor.setUrl(config.getUrl());
        monitor.setLastCheckTime(LocalDateTime.now());

        DataSourceTypeEnum typeEnum = DataSourceTypeEnum.valueOf(config.getType());
        if (typeEnum == null) {
            monitor.setConnectionStatus(false);
            monitor.setErrorMessage("未知的数据源类型");
            return monitor;
        }

        try {
            long startTime = System.currentTimeMillis();
            boolean isConnected = false;
            String errorMsg = null;

            switch (typeEnum) {
                case DATABASE:
                    // 数据库类型：测试JDBC连接
                    isConnected = JdbcUtils.isConnectionOK(config.getUrl(), config.getUsername(), config.getPassword());
                    if (isConnected) {
                        // 获取数据库信息
                        try (Connection conn = DriverManager.getConnection(config.getUrl(), config.getUsername(), config.getPassword())) {
                            DatabaseMetaData metaData = conn.getMetaData();
                            monitor.setDbType(metaData.getDatabaseProductName());
                            monitor.setDbVersion(metaData.getDatabaseProductVersion());
                        }
                    } else {
                        errorMsg = "数据库连接失败";
                    }
                    break;
                case API:
                    // API类型：测试HTTP连接
                    if (config.getConfig() != null) {
                        try {
                            JSONObject configJson = JSON.parseObject(config.getConfig());
                            String baseUrl = configJson.getString("baseUrl");
                            if (baseUrl != null && !baseUrl.isEmpty()) {
                                URL url = new URL(baseUrl);
                                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                                connection.setRequestMethod("GET");
                                connection.setConnectTimeout(5000);
                                connection.setReadTimeout(5000);
                                int responseCode = connection.getResponseCode();
                                isConnected = (responseCode >= 200 && responseCode < 400);
                                if (!isConnected) {
                                    errorMsg = "API返回状态码: " + responseCode;
                                }
                            } else {
                                errorMsg = "API配置中缺少baseUrl";
                            }
                        } catch (Exception e) {
                            errorMsg = "API连接测试失败: " + e.getMessage();
                        }
                    } else {
                        errorMsg = "API配置信息为空";
                    }
                    break;
                case FILE:
                case FTP:
                case KAFKA:
                case MQ:
                    // 其他类型：仅检查配置格式
                    if (config.getConfig() != null && !config.getConfig().isEmpty()) {
                        try {
                            JSON.parseObject(config.getConfig());
                            isConnected = true; // 配置格式正确即认为可用
                        } catch (Exception e) {
                            errorMsg = "配置格式错误: " + e.getMessage();
                        }
                    } else {
                        errorMsg = "配置信息为空";
                    }
                    break;
            }

            long responseTime = System.currentTimeMillis() - startTime;
            monitor.setConnectionStatus(isConnected);
            monitor.setResponseTime(responseTime);
            if (errorMsg != null) {
                monitor.setErrorMessage(errorMsg);
            }
        } catch (Exception e) {
            log.error("检查数据源状态失败: id={}, error={}", id, e.getMessage(), e);
            monitor.setConnectionStatus(false);
            monitor.setErrorMessage(e.getMessage());
        }

        return monitor;
    }

    @Override
    public List<DataSourceMonitorRespVO> checkAllDataSourceStatus() {
        List<DataSourceConfigDO> configList = getDataSourceConfigList();
        List<DataSourceMonitorRespVO> monitorList = new ArrayList<>();

        for (DataSourceConfigDO config : configList) {
            try {
                DataSourceMonitorRespVO monitor = checkDataSourceStatus(config.getId());
                monitorList.add(monitor);
            } catch (Exception e) {
                log.error("检查数据源状态失败: id={}, error={}", config.getId(), e.getMessage());
                // 即使失败也添加监控信息
                DataSourceMonitorRespVO monitor = new DataSourceMonitorRespVO();
                monitor.setId(config.getId());
                monitor.setName(config.getName());
                monitor.setUrl(config.getUrl());
                monitor.setConnectionStatus(false);
                monitor.setErrorMessage(e.getMessage());
                monitor.setLastCheckTime(LocalDateTime.now());
                monitorList.add(monitor);
            }
        }

        return monitorList;
    }

}
