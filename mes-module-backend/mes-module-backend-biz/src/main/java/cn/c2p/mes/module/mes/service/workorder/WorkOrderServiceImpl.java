package cn.c2p.mes.module.mes.service.workorder;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import cn.c2p.mes.module.mes.controller.admin.workorder.vo.*;
import cn.c2p.mes.module.mes.controller.app.workorder.vo.AppWorkOrderListItemVO;
import cn.c2p.mes.module.mes.controller.app.workorder.vo.AppWorkOrderScanRespVO;
import cn.c2p.mes.module.mes.controller.app.workorder.vo.AppWorkOrderScanTaskVO;
import cn.c2p.mes.module.mes.controller.admin.operationlog.vo.OperationLogSaveReqVO;
import cn.c2p.mes.module.mes.dal.dataobject.procedure.ProcedureDO;
import cn.c2p.mes.module.mes.dal.dataobject.workorder.WorkOrderDO;
import cn.c2p.mes.module.mes.dal.dataobject.task.TaskDO;
import cn.c2p.mes.module.mes.dal.dataobject.product.ProductDO;
import cn.c2p.mes.module.mes.dal.dataobject.routeprocedure.RouteProcedureDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.framework.security.core.LoginUser;
import cn.c2p.mes.framework.security.core.util.SecurityFrameworkUtils;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;

import cn.c2p.mes.module.mes.dal.mysql.product.ProductMapper;
import cn.c2p.mes.module.mes.dal.mysql.procedure.ProcedureMapper;
import cn.c2p.mes.module.mes.dal.mysql.routeprocedure.RouteProcedureMapper;
import cn.c2p.mes.module.mes.dal.mysql.task.TaskMapper;
import cn.c2p.mes.module.mes.dal.mysql.record.RecordMapper;
import cn.c2p.mes.module.mes.dal.mysql.workorder.WorkOrderMapper;
import cn.c2p.mes.module.mes.service.operationlog.OperationLogService;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;

import static cn.c2p.mes.framework.common.exception.enums.GlobalErrorCodeConstants.FORBIDDEN;
import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.invalidParamException;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 生产工单 Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class WorkOrderServiceImpl implements WorkOrderService {

    @Resource
    private WorkOrderMapper workOrderMapper;

    @Resource
    private ProductMapper productMapper;
    @Resource
    private ProcedureMapper procedureMapper;
    @Resource
    private RouteProcedureMapper routeProcedureMapper;
    @Resource
    private TaskMapper taskMapper;
    @Resource
    private RecordMapper recordMapper;
    @Resource
    private OperationLogService operationLogService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createWorkOrder(WorkOrderSaveReqVO createReqVO) {
        // 1) 工单号唯一
        WorkOrderDO exist = workOrderMapper.selectByOrderNo(createReqVO.getOrderNo());
        if (exist != null) {
            throw exception(WORK_ORDER_NO_DUPLICATE);
        }
        // 2) 产品校验 + 快照
        ProductDO product = productMapper.selectById(createReqVO.getProductId());
        if (product == null) {
            throw exception(PRODUCT_NOT_EXISTS);
        }
        // 3) 时间校验
        if (createReqVO.getPlanStart() != null && createReqVO.getPlanEnd() != null
                && createReqVO.getPlanEnd().isBefore(createReqVO.getPlanStart())) {
            throw exception(WORK_ORDER_DATE_INVALID);
        }

        WorkOrderDO workOrder = BeanUtils.toBean(createReqVO, WorkOrderDO.class);
        workOrder.setProductName(product.getName());
        workOrder.setProductCode(product.getCode());
        workOrder.setStatus(0);
        workOrder.setGoodQty(BigDecimal.ZERO);
        workOrder.setDefectQty(BigDecimal.ZERO);
        workOrder.setActualStart(null);
        workOrder.setActualEnd(null);
        workOrder.setQrCodeUrl(null);
        // 工序来源：routeId > procedureIds > 产品默认路线
        if (workOrder.getRouteId() == null
                && (createReqVO.getProcedureIds() == null || createReqVO.getProcedureIds().isEmpty())
                && product.getDefaultRouteId() != null) {
            workOrder.setRouteId(product.getDefaultRouteId());
        }
        workOrderMapper.insert(workOrder);

        // 创建任务列表（随工单生成）
        List<TaskDO> tasks = buildTasks(workOrder, createReqVO.getProcedureIds());
        if (!tasks.isEmpty()) {
            for (TaskDO task : tasks) {
                taskMapper.insert(task);
            }
        }

        createOpLog(1, workOrder.getId(), workOrder.getOrderNo(), "CREATE", null);
        return workOrder.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateWorkOrder(WorkOrderSaveReqVO updateReqVO) {
        WorkOrderDO db = validateWorkOrderExists(updateReqVO.getId());

        // 工单号唯一（排除自身）
        WorkOrderDO exist = workOrderMapper.selectByOrderNo(updateReqVO.getOrderNo());
        if (exist != null && !exist.getId().equals(updateReqVO.getId())) {
            throw exception(WORK_ORDER_NO_DUPLICATE);
        }
        // 时间校验
        if (updateReqVO.getPlanStart() != null && updateReqVO.getPlanEnd() != null
                && updateReqVO.getPlanEnd().isBefore(updateReqVO.getPlanStart())) {
            throw exception(WORK_ORDER_DATE_INVALID);
        }

        if (Objects.equals(db.getStatus(), 2) || Objects.equals(db.getStatus(), 3)) {
            throw exception(WORK_ORDER_STATUS_ERROR);
        }

        WorkOrderDO update = BeanUtils.toBean(updateReqVO, WorkOrderDO.class);
        if (Objects.equals(db.getStatus(), 0)) {
            // 未开始：允许改产品（重新快照）
            if (!Objects.equals(db.getProductId(), updateReqVO.getProductId())) {
                ProductDO product = productMapper.selectById(updateReqVO.getProductId());
                if (product == null) {
                    throw exception(PRODUCT_NOT_EXISTS);
                }
                update.setProductName(product.getName());
                update.setProductCode(product.getCode());
            }
            // 未开始状态：仅在显式传入 routeId 或 procedureIds 时，才重建任务列表
            boolean rebuildTasks = updateReqVO.getRouteId() != null || updateReqVO.getProcedureIds() != null;
            if (rebuildTasks) {
                // 若没传 routeId 且 procedureIds 为空，则允许清空任务
                // 若两者都没传但产品有默认路线：不自动套用，避免误改
                taskMapper.delete(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<TaskDO>()
                        .eq(TaskDO::getWorkOrderId, db.getId()));
                WorkOrderDO tmp = BeanUtils.toBean(updateReqVO, WorkOrderDO.class);
                tmp.setId(db.getId());
                tmp.setPlanQty(updateReqVO.getPlanQty() != null ? updateReqVO.getPlanQty() : db.getPlanQty());
                tmp.setProductId(updateReqVO.getProductId() != null ? updateReqVO.getProductId() : db.getProductId());
                tmp.setRouteId(updateReqVO.getRouteId()); // 以入参为准（可为 null，代表不使用路线）
                // 重新生成任务
                List<TaskDO> tasks = buildTasks(tmp, updateReqVO.getProcedureIds());
                if (!tasks.isEmpty()) {
                    for (TaskDO task : tasks) {
                        taskMapper.insert(task);
                    }
                }
            }
        } else if (Objects.equals(db.getStatus(), 1)) {
            // 执行中：只允许修改 remark/planEnd/customFields
            update.setOrderNo(db.getOrderNo());
            update.setProductId(db.getProductId());
            update.setProductName(db.getProductName());
            update.setProductCode(db.getProductCode());
            update.setRouteId(db.getRouteId());
            update.setStatus(db.getStatus());
            update.setPlanQty(db.getPlanQty());
            update.setGoodQty(db.getGoodQty());
            update.setDefectQty(db.getDefectQty());
            update.setPlanStart(db.getPlanStart());
            update.setActualStart(db.getActualStart());
            update.setActualEnd(db.getActualEnd());
            update.setQrCodeUrl(db.getQrCodeUrl());
        }

        workOrderMapper.updateById(update);
        createOpLog(1, db.getId(), db.getOrderNo(), "UPDATE", null);
    }

    private List<TaskDO> buildTasks(WorkOrderDO workOrder, List<Long> procedureIds) {
        // routeId 优先
        if (workOrder.getRouteId() != null) {
            List<RouteProcedureDO> routeProcedures = routeProcedureMapper.selectListByRouteId(workOrder.getRouteId());
            if (routeProcedures == null || routeProcedures.isEmpty()) {
                return Collections.emptyList();
            }
            Set<Long> ids = new LinkedHashSet<>();
            for (RouteProcedureDO rp : routeProcedures) {
                ids.add(rp.getProcedureId());
            }
            List<ProcedureDO> procedures = procedureMapper.selectList(new LambdaQueryWrapperX<ProcedureDO>()
                    .in(ProcedureDO::getId, ids));
            Map<Long, ProcedureDO> procedureMap = new HashMap<>();
            for (ProcedureDO p : procedures) {
                procedureMap.put(p.getId(), p);
            }
            List<TaskDO> tasks = new ArrayList<>();
            for (RouteProcedureDO rp : routeProcedures) {
                ProcedureDO p = procedureMap.get(rp.getProcedureId());
                if (p == null) {
                    throw exception(PROCEDURE_NOT_EXISTS);
                }
                TaskDO task = new TaskDO();
                task.setWorkOrderId(workOrder.getId());
                task.setProcedureId(p.getId());
                task.setProcedureName(p.getName());
                task.setSeq(rp.getSeq());
                task.setStatus(0);
                task.setPricingType(p.getPricingType());
                task.setPlanQty(rp.getPlanQty() != null ? rp.getPlanQty() : workOrder.getPlanQty());
                task.setGoodQty(BigDecimal.ZERO);
                task.setDefectQty(BigDecimal.ZERO);
                BigDecimal ratio = rp.getReportRatio() != null ? rp.getReportRatio() : p.getReportRatio();
                task.setReportRatio(ratio != null ? ratio : BigDecimal.ONE);
                task.setAssigneeIds("[]");
                task.setPlanStart(workOrder.getPlanStart());
                task.setPlanEnd(workOrder.getPlanEnd());
                tasks.add(task);
            }
            return tasks;
        }

        // 手选工序
        if (procedureIds != null) {
            if (procedureIds.isEmpty()) {
                return Collections.emptyList();
            }
            List<ProcedureDO> procedures = procedureMapper.selectList(new LambdaQueryWrapperX<ProcedureDO>()
                    .in(ProcedureDO::getId, new LinkedHashSet<>(procedureIds)));
            Map<Long, ProcedureDO> procedureMap = new HashMap<>();
            for (ProcedureDO p : procedures) {
                procedureMap.put(p.getId(), p);
            }
            List<TaskDO> tasks = new ArrayList<>();
            int seq = 1;
            for (Long pid : procedureIds) {
                ProcedureDO p = procedureMap.get(pid);
                if (p == null) {
                    throw exception(PROCEDURE_NOT_EXISTS);
                }
                TaskDO task = new TaskDO();
                task.setWorkOrderId(workOrder.getId());
                task.setProcedureId(p.getId());
                task.setProcedureName(p.getName());
                task.setSeq(seq++);
                task.setStatus(0);
                task.setPricingType(p.getPricingType());
                task.setPlanQty(workOrder.getPlanQty());
                task.setGoodQty(BigDecimal.ZERO);
                task.setDefectQty(BigDecimal.ZERO);
                task.setReportRatio(p.getReportRatio() != null ? p.getReportRatio() : BigDecimal.ONE);
                task.setAssigneeIds("[]");
                task.setPlanStart(workOrder.getPlanStart());
                task.setPlanEnd(workOrder.getPlanEnd());
                tasks.add(task);
            }
            return tasks;
        }

        return Collections.emptyList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startWorkOrder(Long id) {
        WorkOrderDO db = validateWorkOrderExists(id);
        if (!Objects.equals(db.getStatus(), 0)) {
            throw exception(WORK_ORDER_STATUS_ERROR);
        }
        WorkOrderDO update = new WorkOrderDO();
        update.setId(id);
        update.setStatus(1);
        update.setActualStart(LocalDateTime.now());
        workOrderMapper.updateById(update);
        taskMapper.updateStatusForFirstSeq(id);
        createOpLog(1, id, db.getOrderNo(), "START", null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recallWorkOrder(Long id) {
        WorkOrderDO db = validateWorkOrderExists(id);
        if (Objects.equals(db.getStatus(), 1)) {
            Long approvedCount = recordMapper.selectApprovedCountByWorkOrderId(id);
            if (approvedCount != null && approvedCount > 0) {
                throw exception(WORK_ORDER_RECALL_DENIED);
            }
            WorkOrderDO update = new WorkOrderDO();
            update.setId(id);
            update.setStatus(0);
            update.setActualStart(null);
            workOrderMapper.updateById(update);
            taskMapper.resetStatusByWorkOrderId(id);
        } else if (Objects.equals(db.getStatus(), 2)) {
            WorkOrderDO update = new WorkOrderDO();
            update.setId(id);
            update.setStatus(1);
            update.setActualEnd(null);
            workOrderMapper.updateById(update);
        } else {
            throw exception(WORK_ORDER_STATUS_ERROR);
        }
        createOpLog(1, id, db.getOrderNo(), "RECALL", null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void finishWorkOrder(Long id) {
        WorkOrderDO db = validateWorkOrderExists(id);
        if (!Objects.equals(db.getStatus(), 1)) {
            throw exception(WORK_ORDER_STATUS_ERROR);
        }
        WorkOrderDO update = new WorkOrderDO();
        update.setId(id);
        update.setStatus(2);
        update.setActualEnd(LocalDateTime.now());
        workOrderMapper.updateById(update);
        taskMapper.finishAllByWorkOrderId(id);
        createOpLog(1, id, db.getOrderNo(), "FINISH", null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelWorkOrder(Long id) {
        WorkOrderDO db = validateWorkOrderExists(id);
        if (Objects.equals(db.getStatus(), 2) || Objects.equals(db.getStatus(), 3)) {
            throw exception(WORK_ORDER_STATUS_ERROR);
        }
        WorkOrderDO update = new WorkOrderDO();
        update.setId(id);
        update.setStatus(3);
        workOrderMapper.updateById(update);
        createOpLog(1, id, db.getOrderNo(), "CANCEL", null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long copyWorkOrder(Long id) {
        WorkOrderDO source = validateWorkOrderExists(id);
        // 简单规则：原编号 + 时间戳
        String newOrderNo = source.getOrderNo() + "-COPY-" + System.currentTimeMillis();
        // 再做一次唯一性兜底
        if (workOrderMapper.selectByOrderNo(newOrderNo) != null) {
            newOrderNo = source.getOrderNo() + "-COPY-" + UUID.randomUUID();
        }

        WorkOrderDO target = BeanUtils.toBean(source, WorkOrderDO.class);
        target.setId(null);
        target.setOrderNo(newOrderNo);
        target.setStatus(0);
        target.setPlanStart(LocalDateTime.now());
        target.setPlanEnd(null);
        target.setActualStart(null);
        target.setActualEnd(null);
        target.setGoodQty(BigDecimal.ZERO);
        target.setDefectQty(BigDecimal.ZERO);
        target.setQrCodeUrl(null);
        workOrderMapper.insert(target);

        List<TaskDO> tasks = taskMapper.selectListByWorkOrderId(id);
        for (TaskDO task : tasks) {
            TaskDO newTask = BeanUtils.toBean(task, TaskDO.class);
            newTask.setId(null);
            newTask.setWorkOrderId(target.getId());
            newTask.setStatus(0);
            newTask.setGoodQty(BigDecimal.ZERO);
            newTask.setDefectQty(BigDecimal.ZERO);
            taskMapper.insert(newTask);
        }

        createOpLog(1, target.getId(), target.getOrderNo(), "COPY", "{\"sourceId\":" + id + "}");
        return target.getId();
    }

    @Override
    public void batchStartWorkOrder(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        for (Long id : ids) {
            startWorkOrder(id);
        }
    }

    @Override
    public void batchRecallWorkOrder(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        for (Long id : ids) {
            recallWorkOrder(id);
        }
    }

    @Override
    public void batchFinishWorkOrder(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        for (Long id : ids) {
            finishWorkOrder(id);
        }
    }

    @Override
    public void batchCancelWorkOrder(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        for (Long id : ids) {
            cancelWorkOrder(id);
        }
    }

    @Override
    public void batchDeleteWorkOrder(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        for (Long id : ids) {
            deleteWorkOrder(id);
        }
    }

    @Override
    public void deleteWorkOrder(Long id) {
        // 校验存在
        WorkOrderDO db = validateWorkOrderExists(id);
        // 删除
        workOrderMapper.deleteById(id);
        createOpLog(1, id, db.getOrderNo(), "DELETE", null);
    }

    private WorkOrderDO validateWorkOrderExists(Long id) {
        WorkOrderDO workOrder = workOrderMapper.selectById(id);
        if (workOrder == null) {
            throw exception(WORK_ORDER_NOT_EXISTS);
        }
        return workOrder;
    }

    @Override
    public WorkOrderDO getWorkOrder(Long id) {
        return workOrderMapper.selectById(id);
    }

    @Override
    public PageResult<WorkOrderDO> getWorkOrderPage(WorkOrderPageReqVO pageReqVO) {
        return workOrderMapper.selectPage(pageReqVO);
    }

    private void createOpLog(Integer bizType, Long bizId, String bizNo, String opType, String opContent) {
        LoginUser loginUser = SecurityFrameworkUtils.getLoginUser();
        Long userId = loginUser != null ? loginUser.getId() : null;
        String userName = null;
        if (loginUser != null && loginUser.getInfo() != null) {
            userName = loginUser.getInfo().get(LoginUser.INFO_KEY_NICKNAME);
        }
        if (userName == null && userId != null) {
            userName = String.valueOf(userId);
        }

        OperationLogSaveReqVO reqVO = new OperationLogSaveReqVO();
        reqVO.setBizType(bizType);
        reqVO.setBizId(bizId);
        reqVO.setBizNo(bizNo);
        reqVO.setOpType(opType);
        reqVO.setOpUserId(userId != null ? userId : 0L);
        reqVO.setOpUserName(userName != null ? userName : "SYSTEM");
        reqVO.setOpTime(LocalDateTime.now());
        reqVO.setOpContent(opContent);
        operationLogService.createOperationLog(reqVO);
    }

    @Override
    public AppWorkOrderScanRespVO scanWorkOrderForApp(String qrContent, Long loginUserId) {
        if (loginUserId == null) {
            throw exception(FORBIDDEN);
        }
        Long woId;
        try {
            woId = Long.parseLong(StrUtil.trimToEmpty(qrContent));
        } catch (NumberFormatException e) {
            throw invalidParamException("无效的工单二维码");
        }
        WorkOrderDO wo = validateWorkOrderExists(woId);
        if (!Objects.equals(wo.getStatus(), 1)) {
            if (Objects.equals(wo.getStatus(), 0)) {
                throw exception(WORK_ORDER_NOT_STARTED_FOR_APP);
            }
            if (Objects.equals(wo.getStatus(), 2)) {
                throw exception(WORK_ORDER_ENDED_FOR_APP);
            }
            if (Objects.equals(wo.getStatus(), 3)) {
                throw exception(WORK_ORDER_CANCELLED_FOR_APP);
            }
            throw exception(WORK_ORDER_STATUS_ERROR);
        }
        ProductDO product = productMapper.selectById(wo.getProductId());
        AppWorkOrderScanRespVO vo = new AppWorkOrderScanRespVO();
        vo.setWorkOrderId(wo.getId());
        vo.setOrderNo(wo.getOrderNo());
        vo.setProductName(wo.getProductName());
        vo.setProductSpec(product != null ? product.getSpec() : null);
        vo.setPlanQty(wo.getPlanQty());
        vo.setGoodQty(wo.getGoodQty());
        vo.setDefectQty(wo.getDefectQty());
        vo.setProgressPercent(workOrderProgressPercent(wo));
        List<TaskDO> tasks = taskMapper.selectListByWorkOrderId(woId);
        List<AppWorkOrderScanTaskVO> taskVos = new ArrayList<>();
        for (TaskDO t : tasks) {
            ProcedureDO p = procedureMapper.selectById(t.getProcedureId());
            if (p == null || !isUserAllowedOnProcedure(p, loginUserId)) {
                continue;
            }
            AppWorkOrderScanTaskVO tv = new AppWorkOrderScanTaskVO();
            tv.setTaskId(t.getId());
            tv.setSeq(t.getSeq());
            tv.setProcedureName(t.getProcedureName());
            tv.setPlanQty(t.getPlanQty());
            tv.setGoodQty(t.getGoodQty());
            tv.setDefectQty(t.getDefectQty());
            tv.setStatus(t.getStatus());
            tv.setPricingType(t.getPricingType());
            tv.setIsAssignedToMe(assigneeContains(t.getAssigneeIds(), loginUserId));
            taskVos.add(tv);
        }
        vo.setTasks(taskVos);
        return vo;
    }

    @Override
    public List<AppWorkOrderListItemVO> listMyWorkOrdersForApp(Long loginUserId, Integer status) {
        if (loginUserId == null) {
            throw exception(FORBIDDEN);
        }
        Integer st = status != null ? status : 1;
        List<WorkOrderDO> list = workOrderMapper.selectMyRelatedWorkOrders(loginUserId, st);
        return list.stream().map(this::toAppWorkOrderListItem).toList();
    }

    private AppWorkOrderListItemVO toAppWorkOrderListItem(WorkOrderDO o) {
        AppWorkOrderListItemVO v = new AppWorkOrderListItemVO();
        v.setId(o.getId());
        v.setOrderNo(o.getOrderNo());
        v.setProductName(o.getProductName());
        v.setStatus(o.getStatus());
        v.setPlanQty(o.getPlanQty());
        v.setGoodQty(o.getGoodQty());
        v.setProgressPercent(workOrderProgressPercent(o));
        return v;
    }

    private static BigDecimal workOrderProgressPercent(WorkOrderDO o) {
        BigDecimal plan = o.getPlanQty() == null ? BigDecimal.ZERO : o.getPlanQty();
        BigDecimal good = o.getGoodQty() == null ? BigDecimal.ZERO : o.getGoodQty();
        if (plan.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal p = good.multiply(BigDecimal.valueOf(100)).divide(plan, 2, RoundingMode.HALF_UP);
        if (p.compareTo(BigDecimal.valueOf(100)) > 0) {
            return BigDecimal.valueOf(100).setScale(2, RoundingMode.HALF_UP);
        }
        return p;
    }

    private static List<Long> parseAssigneeIds(String json) {
        if (StrUtil.isBlank(json)) {
            return Collections.emptyList();
        }
        try {
            return JSONUtil.parseArray(json).toList(Long.class);
        } catch (Exception ignored) {
            return Collections.emptyList();
        }
    }

    private static boolean assigneeContains(String assigneeIdsJson, Long userId) {
        return userId != null && parseAssigneeIds(assigneeIdsJson).contains(userId);
    }

    private static boolean isUserAllowedOnProcedure(ProcedureDO procedure, Long userId) {
        if (procedure == null || userId == null) {
            return false;
        }
        String raw = procedure.getAllowedUsers();
        if (StrUtil.isBlank(raw)) {
            return true;
        }
        try {
            List<Long> allowed = JSONUtil.parseArray(raw).toList(Long.class);
            if (CollUtil.isEmpty(allowed)) {
                return true;
            }
            return allowed.contains(userId);
        } catch (Exception e) {
            return true;
        }
    }

}