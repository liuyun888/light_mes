package cn.c2p.mes.module.backend.service.workorder;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.c2p.mes.module.backend.controller.admin.workorder.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.workorder.WorkOrderDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.backend.dal.mysql.workorder.WorkOrderMapper;
import cn.c2p.mes.module.backend.service.commissionflow.CommissionFlowService;
import cn.c2p.mes.module.backend.service.worktask.WorkTaskService;

import java.time.LocalDateTime;
import java.util.List;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.WORK_ORDER_NOT_EXISTS;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.WORK_ORDER_STATUS_NOT_PENDING_AUDIT;

/**
 * 轻MES-任务订单 Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class WorkOrderServiceImpl implements WorkOrderService {

    @Resource
    private WorkOrderMapper workOrderMapper;

    @Resource
    private CommissionFlowService commissionFlowService;

    @Resource
    private WorkTaskService workTaskService;

    /** 待审核 */
    private static final int STATUS_PENDING_AUDIT = 2;
    /** 已完成 */
    private static final int STATUS_FINISHED = 4;
    /** 已驳回 */
    private static final int STATUS_REJECTED = 5;
    /** 任务状态-已结束 */
    private static final int TASK_STATUS_FINISHED = 2;

    @Override
    public Long createWorkOrder(WorkOrderSaveReqVO createReqVO) {
        // 插入
        WorkOrderDO workOrder = BeanUtils.toBean(createReqVO, WorkOrderDO.class);
        workOrderMapper.insert(workOrder);
        // 返回
        return workOrder.getId();
    }

    @Override
    public void updateWorkOrder(WorkOrderSaveReqVO updateReqVO) {
        // 校验存在
        validateWorkOrderExists(updateReqVO.getId());
        // 更新
        WorkOrderDO updateObj = BeanUtils.toBean(updateReqVO, WorkOrderDO.class);
        workOrderMapper.updateById(updateObj);
    }

    @Override
    public void deleteWorkOrder(Long id) {
        // 校验存在
        validateWorkOrderExists(id);
        // 删除
        workOrderMapper.deleteById(id);
    }

    private void validateWorkOrderExists(Long id) {
        if (workOrderMapper.selectById(id) == null) {
            throw exception(WORK_ORDER_NOT_EXISTS);
        }
    }

    @Override
    public WorkOrderDO getWorkOrder(Long id) {
        return workOrderMapper.selectById(id);
    }

    @Override
    public PageResult<WorkOrderDO> getWorkOrderPage(WorkOrderPageReqVO pageReqVO) {
        return workOrderMapper.selectPage(pageReqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmWorkOrder(Long id, Boolean completed, String auditReason) {
        WorkOrderDO order = workOrderMapper.selectById(id);
        if (order == null) {
            throw exception(WORK_ORDER_NOT_EXISTS);
        }
        if (order.getStatus() == null || order.getStatus() != STATUS_PENDING_AUDIT) {
            throw exception(WORK_ORDER_STATUS_NOT_PENDING_AUDIT);
        }
        if (Boolean.TRUE.equals(completed)) {
            order.setStatus(STATUS_FINISHED);
            order.setFinishTime(LocalDateTime.now());
            workOrderMapper.updateById(order);
            // 创建佣金流水（计算税后佣金）
            Long commissionFlowId = commissionFlowService.createFromWorkOrder(order);
            // 自动同步到保服
            try {
                commissionFlowService.syncToInsurance(commissionFlowId);
            } catch (Exception e) {
                // 同步失败不影响工单确认完成，仅记录日志
                // 佣金流水状态会保持为「待同步」，可手动重新同步
            }
            // 校验所属任务：若该任务下所有已认领的工单都已完成，则同步任务状态为已结束
            syncTaskStatusIfAllOrdersCompleted(order.getTaskId());
        } else {
            order.setStatus(STATUS_REJECTED);
            order.setAuditReason(auditReason);
            workOrderMapper.updateById(order);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmWorkOrderBatch(List<Long> ids, Boolean completed, String auditReason) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        for (Long id : ids) {
            confirmWorkOrder(id, completed, auditReason);
        }
    }

    /**
     * 若该任务下所有已认领的工单都已完成，且已领取数量达到总数量，则同步任务状态为已结束
     * 同时，如果任务状态是"已结束"但实际不满足条件，则修复为"已发布"
     *
     * @param taskId 任务ID
     */
    private void syncTaskStatusIfAllOrdersCompleted(Long taskId) {
        if (taskId == null) {
            return;
        }
        // 获取任务信息
        var task = workTaskService.getWorkTask(taskId);
        if (task == null) {
            return;
        }
        // 已认领的工单数（排除已取消）
        long claimedCount = workOrderMapper.selectCountByTaskIdExcludeCanceled(taskId);
        // 已完成的工单数
        long finishedCount = workOrderMapper.selectCountByTaskIdAndStatus(taskId, STATUS_FINISHED);
        // 检查：1. 已领取数量必须达到总数量；2. 所有已领取的工单都已完成
        Integer totalNum = task.getTotalNum();
        if (totalNum == null || totalNum <= 0) {
            return;
        }
        
        Integer currentStatus = task.getStatus();
        boolean shouldBeFinished = claimedCount == totalNum && claimedCount == finishedCount;
        
        if (shouldBeFinished) {
            // 应该标记为"已结束"：已领取数量达到总数量，且所有已领取工单都已完成
            if (Integer.valueOf(1).equals(currentStatus)) {
                // 当前是"已发布"状态，更新为"已结束"
                workTaskService.batchUpdateStatus(Collections.singletonList(taskId), TASK_STATUS_FINISHED);
            }
        } else {
            // 不应该标记为"已结束"：如果当前是"已结束"状态，但实际不满足条件，修复为"已发布"
            if (Integer.valueOf(2).equals(currentStatus)) {
                // 当前是"已结束"状态，但实际不满足条件，修复为"已发布"
                workTaskService.batchUpdateStatus(Collections.singletonList(taskId), 1);
            }
        }
    }

}