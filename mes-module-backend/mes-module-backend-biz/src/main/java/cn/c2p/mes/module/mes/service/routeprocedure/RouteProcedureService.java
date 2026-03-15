package cn.c2p.mes.module.mes.service.routeprocedure;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.mes.controller.admin.routeprocedure.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.routeprocedure.RouteProcedureDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 工艺路线-工序关联（有序） Service 接口
 *
 * @author QQ
 */
public interface RouteProcedureService {

    /**
     * 创建工艺路线-工序关联（有序）
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createRouteProcedure(@Valid RouteProcedureSaveReqVO createReqVO);

    /**
     * 更新工艺路线-工序关联（有序）
     *
     * @param updateReqVO 更新信息
     */
    void updateRouteProcedure(@Valid RouteProcedureSaveReqVO updateReqVO);

    /**
     * 删除工艺路线-工序关联（有序）
     *
     * @param id 编号
     */
    void deleteRouteProcedure(Long id);

    /**
     * 获得工艺路线-工序关联（有序）
     *
     * @param id 编号
     * @return 工艺路线-工序关联（有序）
     */
    RouteProcedureDO getRouteProcedure(Long id);

    /**
     * 获得工艺路线-工序关联（有序）分页
     *
     * @param pageReqVO 分页查询
     * @return 工艺路线-工序关联（有序）分页
     */
    PageResult<RouteProcedureDO> getRouteProcedurePage(RouteProcedurePageReqVO pageReqVO);

}