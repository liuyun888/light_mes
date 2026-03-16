package cn.c2p.mes.module.mes.service.workorder;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.mes.controller.admin.workorder.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.workorder.WorkOrderDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 生产工单 Service 接口
 *
 * @author QQ
 */
public interface WorkOrderService {

    /**
     * 创建生产工单
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createWorkOrder(@Valid WorkOrderSaveReqVO createReqVO);

    /**
     * 更新生产工单
     *
     * @param updateReqVO 更新信息
     */
    void updateWorkOrder(@Valid WorkOrderSaveReqVO updateReqVO);

    /**
     * 开始工单（未开始 -> 执行中）
     */
    void startWorkOrder(Long id);

    /**
     * 撤回工单（执行中 -> 未开始；已结束 -> 执行中）
     */
    void recallWorkOrder(Long id);

    /**
     * 结束工单（执行中 -> 已结束）
     */
    void finishWorkOrder(Long id);

    /**
     * 取消工单（未开始/执行中 -> 已取消，不可恢复）
     */
    void cancelWorkOrder(Long id);

    /**
     * 复制工单（新编号 + 重置状态与累计数）
     *
     * @param id 原工单编号
     * @return 新工单编号
     */
    Long copyWorkOrder(Long id);

    void batchStartWorkOrder(List<Long> ids);

    void batchRecallWorkOrder(List<Long> ids);

    void batchFinishWorkOrder(List<Long> ids);

    void batchCancelWorkOrder(List<Long> ids);

    void batchDeleteWorkOrder(List<Long> ids);

    /**
     * 删除生产工单
     *
     * @param id 编号
     */
    void deleteWorkOrder(Long id);

    /**
     * 获得生产工单
     *
     * @param id 编号
     * @return 生产工单
     */
    WorkOrderDO getWorkOrder(Long id);

    /**
     * 获得生产工单分页
     *
     * @param pageReqVO 分页查询
     * @return 生产工单分页
     */
    PageResult<WorkOrderDO> getWorkOrderPage(WorkOrderPageReqVO pageReqVO);

}