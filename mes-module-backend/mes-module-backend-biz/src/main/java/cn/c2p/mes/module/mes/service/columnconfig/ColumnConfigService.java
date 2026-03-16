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

    // ========== 基础 CRUD ==========

    /**
     * 创建列配置（用户级别）
     */
    Long createColumnConfig(@Valid ColumnConfigSaveReqVO createReqVO);

    /**
     * 更新列配置（用户级别）
     */
    void updateColumnConfig(@Valid ColumnConfigSaveReqVO updateReqVO);

    /**
     * 删除列配置（用户级别）
     */
    void deleteColumnConfig(Long id);

    /**
     * 获得列配置（用户级别）
     */
    ColumnConfigDO getColumnConfig(Long id);

    /**
     * 获得列配置（用户级别）分页
     */
    PageResult<ColumnConfigDO> getColumnConfigPage(ColumnConfigPageReqVO pageReqVO);

    // ========== 业务接口：按用户+页面保存/获取配置 ==========

    /**
     * 获取指定用户、指定页面的列配置；若不存在，返回 null（由调用方决定默认配置）
     */
    ColumnConfigDO getColumnConfig(Long userId, String pageCode);

    /**
     * 保存列配置：按 userId + pageCode 存在则更新，不存在则插入
     */
    void saveColumnConfig(@Valid ColumnConfigSaveReqVO saveReqVO);

}