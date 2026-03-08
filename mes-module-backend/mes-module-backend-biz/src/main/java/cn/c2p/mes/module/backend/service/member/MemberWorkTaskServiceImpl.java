package cn.c2p.mes.module.backend.service.member;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.module.backend.controller.admin.member.vo.worktask.MemberWorkOrderPageReqVO;
import cn.c2p.mes.module.backend.controller.admin.member.vo.worktask.MemberWorkOrderRespVO;
import cn.c2p.mes.module.backend.controller.admin.member.vo.worktask.MemberWorkTaskPageReqVO;
import cn.c2p.mes.module.backend.controller.admin.member.vo.worktask.MemberWorkTaskRespVO;
import cn.c2p.mes.module.backend.dal.dataobject.commissionflow.CommissionFlowDO;
import cn.c2p.mes.module.backend.dal.dataobject.taxconfig.TaxConfigDO;
import cn.c2p.mes.module.backend.dal.dataobject.userinfo.UserInfoDO;
import cn.c2p.mes.module.backend.dal.dataobject.workorder.WorkOrderDO;
import cn.c2p.mes.module.backend.dal.dataobject.worktask.WorkTaskDO;
import cn.c2p.mes.module.backend.dal.mysql.commissionflow.CommissionFlowMapper;
import cn.c2p.mes.module.backend.dal.mysql.userinfo.UserInfoMapper;
import cn.c2p.mes.module.backend.dal.mysql.workorder.WorkOrderMapper;
import cn.c2p.mes.module.backend.dal.mysql.worktask.WorkTaskMapper;
import cn.c2p.mes.module.backend.service.taxconfig.TaxConfigService;
import cn.c2p.mes.module.system.api.dept.DeptApi;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import cn.c2p.mes.module.system.api.dept.dto.DeptRespDTO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 会员端任务大厅 Service 实现
 */
@Service
public class MemberWorkTaskServiceImpl implements MemberWorkTaskService {

    /** 已发布状态 */
    private static final int STATUS_PUBLISHED = 1;
    /** 工单-待执行 */
    private static final int ORDER_STATUS_PENDING_EXECUTE = 1;
    /** 工单-待审核 */
    private static final int ORDER_STATUS_PENDING_AUDIT = 2;
    /** 工单-已完成 */
    private static final int ORDER_STATUS_FINISHED = 4;

    @Resource
    private WorkTaskMapper workTaskMapper;

    @Resource
    private CommissionFlowMapper commissionFlowMapper;

    @Resource
    private WorkOrderMapper workOrderMapper;

    @Resource
    private UserInfoMapper userInfoMapper;

    @Resource
    private DeptApi deptApi;

    @Resource
    private TaxConfigService taxConfigService;

    @Override
    public PageResult<MemberWorkTaskRespVO> getTaskPage(Long userId, MemberWorkTaskPageReqVO reqVO) {
        // 1. 查询用户信息，判断签约状态及部门（已签约 = 有合同且已人脸认证通过）
        UserInfoDO userInfo = userInfoMapper.selectById(userId);
        boolean isSigned = userInfo != null && StringUtils.hasText(userInfo.getContractUrl())
                && Boolean.TRUE.equals(userInfo.getIsFaceVerified());
        Long userDeptId = userInfo != null ? userInfo.getDeptId() : null;
        // 有部门时仅展示本部门任务；无部门时展示全部（但领取时仍校验部门）
        Long effectiveDeptId = reqVO.getDeptId() != null ? reqVO.getDeptId() : userDeptId;

        // 2. 查询任务列表（仅已发布，有部门则按部门过滤，截止时间未过期）
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        LambdaQueryWrapper<WorkTaskDO> wrapper =
                new cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX<WorkTaskDO>()
                .eq(WorkTaskDO::getStatus, STATUS_PUBLISHED)
                .eqIfPresent(WorkTaskDO::getDeptId, effectiveDeptId)
                .likeIfPresent(WorkTaskDO::getTitle, reqVO.getTitle())
                .and(w -> w.isNull(WorkTaskDO::getDeadlineTime).or().ge(WorkTaskDO::getDeadlineTime, now))
                .orderByDesc(WorkTaskDO::getId);
        PageResult<WorkTaskDO> pageResult = workTaskMapper.selectPage(reqVO, wrapper);

        List<WorkTaskDO> list = pageResult.getList();
        if (list.isEmpty()) {
            return PageResult.empty();
        }

        // 3. 查询部门名称
        List<Long> deptIds = list.stream().map(WorkTaskDO::getDeptId).distinct().collect(Collectors.toList());
        Map<Long, DeptRespDTO> deptMap = deptApi.getDeptMap(deptIds);

        // 4. 统计每个任务的已领取数量，以及当前用户已领取的任务ID
        List<Long> taskIds = list.stream().map(WorkTaskDO::getId).collect(Collectors.toList());
        List<WorkOrderDO> orders = workOrderMapper.selectList(
                new cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX<WorkOrderDO>()
                        .in(WorkOrderDO::getTaskId, taskIds));
        Map<Long, Long> receivedCountMap = orders.stream()
                .collect(Collectors.groupingBy(WorkOrderDO::getTaskId, Collectors.counting()));
        Set<Long> userReceivedTaskIds = orders.stream()
                .filter(o -> Long.valueOf(userId).equals(o.getUserId()))
                .map(WorkOrderDO::getTaskId)
                .collect(Collectors.toSet());
        Map<Long, Integer> userOrderStatusMap = orders.stream()
                .filter(o -> Long.valueOf(userId).equals(o.getUserId()))
                .collect(Collectors.toMap(WorkOrderDO::getTaskId, WorkOrderDO::getStatus, (a, b) -> b));
        // 批量查询用户已完成工单的佣金流水（避免在循环中逐个查询）
        Map<Long, BigDecimal> taskIdToRealAmountMap = new java.util.HashMap<>();
        List<WorkOrderDO> userFinishedOrders = orders.stream()
                .filter(o -> Long.valueOf(userId).equals(o.getUserId())
                        && Integer.valueOf(ORDER_STATUS_FINISHED).equals(o.getStatus()))
                .collect(Collectors.toList());
        if (!userFinishedOrders.isEmpty()) {
            List<Long> finishedOrderIds = userFinishedOrders.stream()
                    .map(WorkOrderDO::getId)
                    .collect(Collectors.toList());
            // 批量查询佣金流水
            List<CommissionFlowDO> flows = commissionFlowMapper.selectList(
                    new cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX<CommissionFlowDO>()
                            .in(CommissionFlowDO::getOrderId, finishedOrderIds));
            Map<Long, CommissionFlowDO> orderIdToFlowMap = flows.stream()
                    .collect(Collectors.toMap(CommissionFlowDO::getOrderId, f -> f));
            Map<Long, Long> taskIdToOrderIdMap = userFinishedOrders.stream()
                    .collect(Collectors.toMap(WorkOrderDO::getTaskId, WorkOrderDO::getId, (a, b) -> b));
            for (Map.Entry<Long, Long> entry : taskIdToOrderIdMap.entrySet()) {
                Long taskId = entry.getKey();
                Long orderId = entry.getValue();
                CommissionFlowDO flow = orderIdToFlowMap.get(orderId);
                if (flow != null && flow.getRealAmount() != null) {
                    taskIdToRealAmountMap.put(taskId, flow.getRealAmount());
                }
            }
        }

        // 5. 组装返回
        List<MemberWorkTaskRespVO> respList = list.stream().map(task -> {
            MemberWorkTaskRespVO vo = new MemberWorkTaskRespVO();
            vo.setId(task.getId());
            vo.setDeptId(task.getDeptId());
            DeptRespDTO dept = deptMap.get(task.getDeptId());
            vo.setDeptName(dept != null ? dept.getName() : null);
            vo.setTitle(task.getTitle());
            vo.setContent(task.getContent());
            vo.setPrice(task.getPrice());
            vo.setTotalNum(task.getTotalNum());
            vo.setReceivedNum(receivedCountMap.getOrDefault(task.getId(), 0L).intValue());
            vo.setStatus(task.getStatus());
            vo.setDeadlineTime(task.getDeadlineTime());
            vo.setIsSigned(isSigned);
            vo.setReceived(userReceivedTaskIds.contains(task.getId()));
            if (userReceivedTaskIds.contains(task.getId())) {
                Integer orderStatus = userOrderStatusMap.get(task.getId());
                vo.setOrderStatus(orderStatus);
                // 只有已完成审核的工单才显示税后金额（从佣金流水获取）
                if (Integer.valueOf(ORDER_STATUS_FINISHED).equals(orderStatus)) {
                    BigDecimal realAmount = taskIdToRealAmountMap.get(task.getId());
                    if (realAmount != null) {
                        vo.setRealAmount(realAmount);
                    }
                }
                // 未完成的任务不设置 realAmount，避免不必要的税费计算查询
            }
            // 未领取的任务不设置 realAmount，避免不必要的税费计算查询
            vo.setCreateTime(task.getCreateTime());
            return vo;
        }).collect(Collectors.toList());

        return new PageResult<>(respList, pageResult.getTotal());
    }

    @Override
    public MemberWorkTaskRespVO getTask(Long userId, Long taskId) {
        WorkTaskDO task = workTaskMapper.selectById(taskId);
        if (task == null) {
            throw exception(TASK_CANNOT_RECEIVE);
        }
        // 已结束或非已发布状态：仅当用户曾领取过该任务（有工单）时允许查看详情
        boolean userHasOrder = workOrderMapper.selectCountByTaskIdAndUserId(taskId, userId) > 0;
        if (task.getStatus() == null || task.getStatus() != STATUS_PUBLISHED) {
            if (!userHasOrder) {
                throw exception(TASK_CANNOT_RECEIVE);
            }
            return buildTaskDetailVo(task, userId, userHasOrder);
        }
        LocalDateTime now = LocalDateTime.now();
        if (task.getDeadlineTime() != null && task.getDeadlineTime().isBefore(now)) {
            if (!userHasOrder) {
                throw exception(TASK_CANNOT_RECEIVE);
            }
            return buildTaskDetailVo(task, userId, userHasOrder);
        }
        return buildTaskDetailVo(task, userId, userHasOrder);
    }

    /** 组装任务详情 VO（签约状态、是否已领取、工单状态、税后佣金等） */
    private MemberWorkTaskRespVO buildTaskDetailVo(WorkTaskDO task, Long userId, boolean received) {
        Long taskId = task.getId();
        UserInfoDO userInfo = userInfoMapper.selectById(userId);
        boolean isSigned = userInfo != null && StringUtils.hasText(userInfo.getContractUrl())
                && Boolean.TRUE.equals(userInfo.getIsFaceVerified());
        DeptRespDTO dept = deptApi.getDept(task.getDeptId());
        long receivedCount = workOrderMapper.selectCountByTaskId(taskId);

        MemberWorkTaskRespVO vo = new MemberWorkTaskRespVO();
        vo.setId(task.getId());
        vo.setDeptId(task.getDeptId());
        vo.setDeptName(dept != null ? dept.getName() : null);
        vo.setTitle(task.getTitle());
        vo.setContent(task.getContent());
        vo.setPrice(task.getPrice());
        vo.setTotalNum(task.getTotalNum());
        vo.setReceivedNum((int) receivedCount);
        vo.setStatus(task.getStatus());
        vo.setDeadlineTime(task.getDeadlineTime());
        vo.setIsSigned(isSigned);
        vo.setReceived(received);
        if (received) {
            WorkOrderDO userOrder = workOrderMapper.selectOneByTaskIdAndUserId(taskId, userId);
            if (userOrder != null) {
                vo.setOrderStatus(userOrder.getStatus());
                // 只有已完成审核的工单才显示税后佣金（从佣金流水取）
                if (Integer.valueOf(ORDER_STATUS_FINISHED).equals(userOrder.getStatus())) {
                    CommissionFlowDO flow = commissionFlowMapper.selectOneByOrderId(userOrder.getId());
                    if (flow != null && flow.getRealAmount() != null) {
                        vo.setRealAmount(flow.getRealAmount());
                    }
                    // 如果没有佣金流水，不设置 realAmount，避免不必要的税费计算查询
                }
                // 未完成的任务不设置 realAmount，避免不必要的税费计算查询
            }
        }
        // 未领取的任务不设置 realAmount，避免不必要的税费计算查询
        vo.setCreateTime(task.getCreateTime());
        return vo;
    }

    /** 按个税配置计算税后佣金（预览用，假设为当月第一笔） */
    private BigDecimal calcRealAmount(BigDecimal price) {
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            return price != null ? price : BigDecimal.ZERO;
        }
        LocalDate now = LocalDate.now();
        int month = now.getMonthValue();
        // 计算应纳税所得额 = 累计金额 * (1-20%) - 累计减除费用(5000*月份数)
        // 预览时假设这是当月第一笔，累计金额就是当前金额
        BigDecimal taxableAmount = taxConfigService.calcTaxableAmount(price, month);
        TaxConfigDO config = taxConfigService.getTaxConfigForAmount(taxableAmount, now);
        BigDecimal tax = taxConfigService.calcTaxAmount(taxableAmount, config);
        return price.subtract(tax);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long receiveTask(Long userId, Long taskId) {
        WorkTaskDO task = workTaskMapper.selectById(taskId);
        if (task == null || task.getStatus() == null || task.getStatus() != STATUS_PUBLISHED) {
            throw exception(TASK_CANNOT_RECEIVE);
        }
        LocalDateTime now = LocalDateTime.now();
        if (task.getDeadlineTime() != null && task.getDeadlineTime().isBefore(now)) {
            throw exception(TASK_CANNOT_RECEIVE);
        }
        UserInfoDO userInfo = userInfoMapper.selectById(userId);
        if (userInfo == null || !StringUtils.hasText(userInfo.getContractUrl())
                || !Boolean.TRUE.equals(userInfo.getIsFaceVerified())) {
            throw exception(TASK_NOT_SIGNED);
        }
        Long userDeptId = userInfo.getDeptId();
        if (userDeptId == null) {
            throw exception(TASK_NO_DEPT);
        }
        if (!userDeptId.equals(task.getDeptId())) {
            throw exception(TASK_DEPT_MISMATCH);
        }
        if (workOrderMapper.selectCountByTaskIdAndUserId(taskId, userId) > 0) {
            throw exception(TASK_ALREADY_RECEIVED);
        }
        long receivedCount = workOrderMapper.selectCountByTaskId(taskId);
        if (receivedCount >= task.getTotalNum()) {
            throw exception(TASK_FULL);
        }
        WorkOrderDO order = WorkOrderDO.builder()
                .taskId(taskId)
                .userId(userId)
                .deptId(task.getDeptId())
                .status(1)
                .amount(task.getPrice() != null ? task.getPrice() : BigDecimal.ZERO)
                .receiveTime(now)
                .build();
        workOrderMapper.insert(order);
        return order.getId();
    }

    @Override
    public void submitTask(Long userId, Long taskId) {
        WorkOrderDO order = workOrderMapper.selectOneByTaskIdAndUserIdAndStatus(taskId, userId, ORDER_STATUS_PENDING_EXECUTE);
        if (order == null) {
            throw exception(WORK_ORDER_NOT_PENDING_EXECUTE);
        }
        order.setStatus(ORDER_STATUS_PENDING_AUDIT);
        order.setSubmitTime(LocalDateTime.now());
        workOrderMapper.updateById(order);
    }

    @Override
    public PageResult<MemberWorkOrderRespVO> getMyWorkOrderPage(Long userId, MemberWorkOrderPageReqVO reqVO) {
        boolean completed = "completed".equalsIgnoreCase(reqVO.getStatus());
        List<Integer> statusList = completed
                ? Arrays.asList(ORDER_STATUS_FINISHED)
                : Arrays.asList(ORDER_STATUS_PENDING_EXECUTE, ORDER_STATUS_PENDING_AUDIT);
        PageResult<WorkOrderDO> pageResult = workOrderMapper.selectPageByUserIdAndStatus(
                reqVO, userId, statusList, completed);
        List<WorkOrderDO> list = pageResult.getList();
        if (list.isEmpty()) {
            return PageResult.empty();
        }
        List<Long> taskIds = list.stream().map(WorkOrderDO::getTaskId).distinct().collect(Collectors.toList());
        Map<Long, WorkTaskDO> taskMap = workTaskMapper.selectBatchIds(taskIds).stream()
                .collect(Collectors.toMap(WorkTaskDO::getId, t -> t));
        List<MemberWorkOrderRespVO> respList = list.stream().map(order -> {
            MemberWorkOrderRespVO vo = new MemberWorkOrderRespVO();
            vo.setOrderId(order.getId());
            vo.setTaskId(order.getTaskId());
            WorkTaskDO task = taskMap.get(order.getTaskId());
            vo.setTaskTitle(task != null ? task.getTitle() : null);
            vo.setOrderStatus(order.getStatus());
            vo.setFinishTime(order.getFinishTime());
            vo.setAmount(order.getAmount());
            if (completed) {
                CommissionFlowDO flow = commissionFlowMapper.selectOneByOrderId(order.getId());
                vo.setRealAmount(flow != null ? flow.getRealAmount() : null);
            }
            return vo;
        }).collect(Collectors.toList());
        return new PageResult<>(respList, pageResult.getTotal());
    }
}
