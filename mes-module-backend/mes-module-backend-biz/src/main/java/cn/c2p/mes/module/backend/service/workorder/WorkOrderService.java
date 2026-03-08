package cn.c2p.mes.module.backend.service.workorder;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.backend.controller.admin.workorder.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.workorder.WorkOrderDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 轻MES-任务订单 Service 接口
 *
 * @author QQ
 */
public interface WorkOrderService {

    /**
     * 创建轻MES-任务订单
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createWorkOrder(@Valid WorkOrderSaveReqVO createReqVO);

    /**
     * 更新轻MES-任务订单
     *
     * @param updateReqVO 更新信息
     */
    void updateWorkOrder(@Valid WorkOrderSaveReqVO updateReqVO);

    /**
     * 删除轻MES-任务订单
     *
     * @param id 编号
     */
    void deleteWorkOrder(Long id);

    /**
     * 获得轻MES-任务订单
     *
     * @param id 编号
     * @return 轻MES-任务订单
     */
    WorkOrderDO getWorkOrder(Long id);

    /**
     * 获得轻MES-任务订单分页
     *
     * @param pageReqVO 分页查询
     * @return 轻MES-任务订单分页
     */
    PageResult<WorkOrderDO> getWorkOrderPage(WorkOrderPageReqVO pageReqVO);

    /**
     * 确认工单（客户确认完成/未完成）。仅状态为待审核(2)的工单可确认。
     * 确认完成：状态改为已完成(4)、记录完成时间，并生成佣金流水。
     * 确认未完成：状态改为已驳回(5)、记录驳回原因。
     *
     * @param id          订单ID
     * @param completed   是否完成
     * @param auditReason 驳回原因（completed=false 时使用）
     */
    void confirmWorkOrder(Long id, Boolean completed, String auditReason);

    /**
     * 批量确认工单
     *
     * @param ids         订单ID列表
     * @param completed   是否完成
     * @param auditReason 驳回原因（completed=false 时使用）
     */
    void confirmWorkOrderBatch(java.util.List<Long> ids, Boolean completed, String auditReason);

}