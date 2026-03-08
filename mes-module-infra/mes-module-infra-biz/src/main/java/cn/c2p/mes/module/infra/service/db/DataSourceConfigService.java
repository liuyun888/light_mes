package cn.c2p.mes.module.infra.service.db;

import cn.c2p.mes.module.infra.controller.admin.db.vo.DataSourceConfigSaveReqVO;
import cn.c2p.mes.module.infra.controller.admin.db.vo.DataSourceMonitorRespVO;
import cn.c2p.mes.module.infra.dal.dataobject.db.DataSourceConfigDO;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 数据源配置 Service 接口
 *
 * @author lyk
 */
public interface DataSourceConfigService {

    /**
     * 创建数据源配置
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createDataSourceConfig(@Valid DataSourceConfigSaveReqVO createReqVO);

    /**
     * 更新数据源配置
     *
     * @param updateReqVO 更新信息
     */
    void updateDataSourceConfig(@Valid DataSourceConfigSaveReqVO updateReqVO);

    /**
     * 删除数据源配置
     *
     * @param id 编号
     */
    void deleteDataSourceConfig(Long id);

    /**
     * 获得数据源配置
     *
     * @param id 编号
     * @return 数据源配置
     */
    DataSourceConfigDO getDataSourceConfig(Long id);

    /**
     * 获得数据源配置列表
     *
     * @return 数据源配置列表
     */
    List<DataSourceConfigDO> getDataSourceConfigList();

    /**
     * 检查数据源连接状态
     *
     * @param id 数据源ID
     * @return 监控信息
     */
    DataSourceMonitorRespVO checkDataSourceStatus(Long id);

    /**
     * 检查所有数据源连接状态
     *
     * @return 所有数据源的监控信息列表
     */
    List<DataSourceMonitorRespVO> checkAllDataSourceStatus();

}
