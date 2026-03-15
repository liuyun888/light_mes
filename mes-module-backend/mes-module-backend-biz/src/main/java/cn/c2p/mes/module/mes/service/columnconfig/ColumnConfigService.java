package cn.c2p.mes.module.mes.service.columnconfig;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.mes.controller.admin.columnconfig.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.columnconfig.ColumnConfigDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 列配置（用户级别） Service 接口
 *
 * @author QQ
 */
public interface ColumnConfigService {

    /**
     * 创建列配置（用户级别）
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createColumnConfig(@Valid ColumnConfigSaveReqVO createReqVO);

    /**
     * 更新列配置（用户级别）
     *
     * @param updateReqVO 更新信息
     */
    void updateColumnConfig(@Valid ColumnConfigSaveReqVO updateReqVO);

    /**
     * 删除列配置（用户级别）
     *
     * @param id 编号
     */
    void deleteColumnConfig(Long id);

    /**
     * 获得列配置（用户级别）
     *
     * @param id 编号
     * @return 列配置（用户级别）
     */
    ColumnConfigDO getColumnConfig(Long id);

    /**
     * 获得列配置（用户级别）分页
     *
     * @param pageReqVO 分页查询
     * @return 列配置（用户级别）分页
     */
    PageResult<ColumnConfigDO> getColumnConfigPage(ColumnConfigPageReqVO pageReqVO);

}