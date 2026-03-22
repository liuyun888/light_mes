package cn.c2p.mes.module.mes.service.record;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.util.collection.CollectionUtils;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.framework.security.core.LoginUser;
import cn.c2p.mes.framework.security.core.service.SecurityFrameworkService;
import cn.c2p.mes.framework.security.core.util.SecurityFrameworkUtils;
import cn.c2p.mes.module.mes.controller.admin.operationlog.vo.OperationLogSaveReqVO;
import cn.c2p.mes.module.mes.controller.admin.record.vo.*;
import cn.c2p.mes.module.mes.controller.app.record.vo.AppRecordCreateRespVO;
import cn.c2p.mes.module.mes.dal.dataobject.defectitem.DefectItemDO;
import cn.c2p.mes.module.mes.dal.dataobject.procedure.ProcedureDO;
import cn.c2p.mes.module.mes.dal.dataobject.record.RecordDO;
import cn.c2p.mes.module.mes.dal.dataobject.task.TaskDO;
import cn.c2p.mes.module.mes.dal.dataobject.workorder.WorkOrderDO;
import cn.c2p.mes.module.mes.dal.mysql.defectitem.DefectItemMapper;
import cn.c2p.mes.module.mes.dal.mysql.procedure.ProcedureMapper;
import cn.c2p.mes.module.mes.dal.mysql.record.RecordMapper;
import cn.c2p.mes.module.mes.dal.mysql.task.TaskMapper;
import cn.c2p.mes.module.mes.dal.mysql.workorder.WorkOrderMapper;
import cn.c2p.mes.module.mes.service.customevent.CustomEventService;
import cn.c2p.mes.module.mes.service.operationlog.OperationLogService;
import cn.c2p.mes.module.system.api.user.AdminUserApi;
import cn.c2p.mes.module.system.api.user.dto.AdminUserRespDTO;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static cn.c2p.mes.framework.common.exception.enums.GlobalErrorCodeConstants.FORBIDDEN;
import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.invalidParamException;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

@Service
@Validated
public class RecordServiceImpl implements RecordService {

    private static final int MAX_PHOTOS = 10;

    @Resource
    private RecordMapper recordMapper;
    @Resource
    private TaskMapper taskMapper;
    @Resource
    private WorkOrderMapper workOrderMapper;
    @Resource
    private ProcedureMapper procedureMapper;
    @Resource
    private DefectItemMapper defectItemMapper;
    @Resource
    private AdminUserApi adminUserApi;
    @Resource
    private OperationLogService operationLogService;
    @Resource
    private RecordWageCalculator recordWageCalculator;
    @Resource
    private CustomEventService customEventService;
    @Resource
    private SecurityFrameworkService securityFrameworkService;
    @Resource
    private PlatformTransactionManager transactionManager;
    private TransactionTemplate transactionTemplate;

    @PostConstruct
    void initTransactionTemplate() {
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createRecord(RecordSaveReqVO reqVO) {
        return insertRecord(reqVO, false, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppRecordCreateRespVO createRecordForApp(RecordSaveReqVO reqVO, Long loginUserId) {
        if (loginUserId == null) {
            throw exception(FORBIDDEN);
        }
        // 小程序端报工人固定为当前登录用户
        reqVO.setUserId(loginUserId);
        Long recordId = insertRecord(reqVO, false, null, true);
        RecordDO inserted = recordMapper.selectById(recordId);
        TaskDO task = taskMapper.selectById(reqVO.getTaskId());
        AppRecordCreateRespVO vo = new AppRecordCreateRespVO();
        vo.setRecordId(recordId);
        vo.setWagePreview(inserted != null && inserted.getWageAmount() != null ? inserted.getWageAmount() : BigDecimal.ZERO);
        if (task != null) {
            vo.setTaskGoodQty(task.getGoodQty());
            vo.setTaskPlanQty(task.getPlanQty());
            vo.setProgressPercent(calcTaskProgressPercent(task));
        } else {
            vo.setTaskGoodQty(BigDecimal.ZERO);
            vo.setTaskPlanQty(BigDecimal.ZERO);
            vo.setProgressPercent(BigDecimal.ZERO);
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRecordForApp(RecordSaveReqVO reqVO, Long loginUserId) {
        if (reqVO.getId() == null) {
            throw invalidParamException("编辑时ID不能为空");
        }
        if (loginUserId == null) {
            throw exception(FORBIDDEN);
        }
        RecordDO db = validateRecordExists(reqVO.getId());
        if (!Objects.equals(db.getUserId(), loginUserId)) {
            throw exception(FORBIDDEN);
        }
        if (!Objects.equals(db.getStatus(), 0)) {
            throw exception(RECORD_ALREADY_APPROVED);
        }
        TaskDO task = taskMapper.selectById(db.getTaskId());

        if (reqVO.getTaskId() != null && !Objects.equals(reqVO.getTaskId(), db.getTaskId())) {
            throw invalidParamException("不允许修改任务/工序");
        }

        BigDecimal rawGood = reqVO.getGoodQty() != null ? reqVO.getGoodQty() : BigDecimal.ZERO;
        BigDecimal defectQty = reqVO.getDefectQty() != null ? reqVO.getDefectQty() : BigDecimal.ZERO;
        if (rawGood.compareTo(BigDecimal.ZERO) <= 0 && defectQty.compareTo(BigDecimal.ZERO) <= 0) {
            throw exception(RECORD_QTY_REQUIRED);
        }
        BigDecimal ratio = task.getReportRatio() != null ? task.getReportRatio() : BigDecimal.ONE;
        BigDecimal newActualGood = rawGood.multiply(ratio).setScale(4, RoundingMode.HALF_UP);
        validateDefectDetail(defectQty, reqVO.getDefectDetail());
        List<DefectDetailVO> defectDetails = enrichDefectNames(reqVO.getDefectDetail());

        Integer pricingType = task.getPricingType();
        Integer workMinutes = null;
        if (Objects.equals(pricingType, 2)) {
            if (reqVO.getStartTime() == null || reqVO.getEndTime() == null) {
                throw invalidParamException("计时工序必须填写开始与结束时间");
            }
            if (!reqVO.getEndTime().isAfter(reqVO.getStartTime())) {
                throw exception(RECORD_TIME_INVALID);
            }
            workMinutes = (int) Duration.between(reqVO.getStartTime(), reqVO.getEndTime()).toMinutes();
        } else if (Objects.equals(pricingType, 3) && reqVO.getStartTime() != null && reqVO.getEndTime() != null) {
            if (!reqVO.getEndTime().isAfter(reqVO.getStartTime())) {
                throw exception(RECORD_TIME_INVALID);
            }
            workMinutes = (int) Duration.between(reqVO.getStartTime(), reqVO.getEndTime()).toMinutes();
        }

        validatePhotos(reqVO.getPhotos());
        WorkOrderDO wo = workOrderMapper.selectById(db.getWorkOrderId());
        BigDecimal wage = recordWageCalculator.calculate(wo.getProductId(), task.getProcedureId(), db.getUserId(),
                pricingType, newActualGood, workMinutes);

        BigDecimal goodDiff = newActualGood.subtract(db.getGoodQty() != null ? db.getGoodQty() : BigDecimal.ZERO);
        BigDecimal defectDiff = defectQty.subtract(db.getDefectQty() != null ? db.getDefectQty() : BigDecimal.ZERO);

        RecordDO patch = new RecordDO();
        patch.setId(db.getId());
        patch.setReportQty(rawGood);
        patch.setGoodQty(newActualGood);
        patch.setDefectQty(defectQty);
        patch.setDefectDetail(CollUtil.isEmpty(defectDetails) ? null : JSONUtil.toJsonStr(defectDetails));
        patch.setStartTime(reqVO.getStartTime());
        patch.setEndTime(reqVO.getEndTime());
        patch.setWorkMinutes(workMinutes);
        patch.setWageAmount(wage);
        patch.setPhotos(toJsonOrNull(reqVO.getPhotos()));
        patch.setCollectData(toJsonOrNull(reqVO.getCollectData()));
        patch.setCustomFields(toJsonOrNull(reqVO.getCustomFields()));
        patch.setRemark(reqVO.getRemark());
        recordMapper.updateById(patch);

        if (goodDiff.compareTo(BigDecimal.ZERO) != 0 || defectDiff.compareTo(BigDecimal.ZERO) != 0) {
            taskMapper.incrementGoodDefectQty(task.getId(), goodDiff, defectDiff);
            workOrderMapper.incrementGoodDefectQty(wo.getId(), goodDiff, defectDiff);
        }

        createOpLog(3, db.getId(), wo.getOrderNo(), "UPDATE", null);
    }

    private static BigDecimal calcTaskProgressPercent(TaskDO task) {
        if (task.getPlanQty() == null || task.getPlanQty().compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal good = task.getGoodQty() != null ? task.getGoodQty() : BigDecimal.ZERO;
        BigDecimal p = good.multiply(BigDecimal.valueOf(100))
                .divide(task.getPlanQty(), 2, RoundingMode.HALF_UP);
        if (p.compareTo(BigDecimal.valueOf(100)) > 0) {
            return BigDecimal.valueOf(100).setScale(2, RoundingMode.HALF_UP);
        }
        return p;
    }

    private Long insertRecord(RecordSaveReqVO reqVO, boolean importMode, Integer forceStatus) {
        return insertRecord(reqVO, importMode, forceStatus, false);
    }

    private Long insertRecord(RecordSaveReqVO reqVO, boolean importMode, Integer forceStatus, boolean appMode) {
        TaskDO task = taskMapper.selectById(reqVO.getTaskId());
        if (task == null) {
            throw exception(TASK_NOT_EXISTS);
        }
        WorkOrderDO wo = workOrderMapper.selectById(task.getWorkOrderId());
        if (wo == null) {
            throw exception(WORK_ORDER_NOT_EXISTS);
        }
        if (!Objects.equals(wo.getStatus(), 1)) {
            throw exception(WORK_ORDER_STATUS_ERROR);
        }
        if (Objects.equals(task.getStatus(), 2)) {
            throw exception(TASK_ALREADY_FINISHED);
        }
        ProcedureDO procedure = procedureMapper.selectById(task.getProcedureId());
        if (procedure == null) {
            throw exception(PROCEDURE_NOT_EXISTS);
        }

        assertCreateReporterPermission(procedure, reqVO.getUserId(), importMode, appMode);

        BigDecimal rawGood = reqVO.getGoodQty() != null ? reqVO.getGoodQty() : BigDecimal.ZERO;
        BigDecimal defectQty = reqVO.getDefectQty() != null ? reqVO.getDefectQty() : BigDecimal.ZERO;
        if (rawGood.compareTo(BigDecimal.ZERO) <= 0 && defectQty.compareTo(BigDecimal.ZERO) <= 0) {
            throw exception(RECORD_QTY_REQUIRED);
        }

        BigDecimal ratio = task.getReportRatio() != null ? task.getReportRatio() : BigDecimal.ONE;
        BigDecimal actualGood = rawGood.multiply(ratio).setScale(4, RoundingMode.HALF_UP);

        validateDefectDetail(defectQty, reqVO.getDefectDetail());
        List<DefectDetailVO> defectDetails = enrichDefectNames(reqVO.getDefectDetail());

        Integer pricingType = task.getPricingType();
        Integer workMinutes = null;
        if (Objects.equals(pricingType, 2)) {
            if (reqVO.getStartTime() == null || reqVO.getEndTime() == null) {
                throw invalidParamException("计时工序必须填写开始与结束时间");
            }
            if (!reqVO.getEndTime().isAfter(reqVO.getStartTime())) {
                throw exception(RECORD_TIME_INVALID);
            }
            workMinutes = (int) Duration.between(reqVO.getStartTime(), reqVO.getEndTime()).toMinutes();
        } else if (Objects.equals(pricingType, 3) && reqVO.getStartTime() != null && reqVO.getEndTime() != null) {
            if (!reqVO.getEndTime().isAfter(reqVO.getStartTime())) {
                throw exception(RECORD_TIME_INVALID);
            }
            workMinutes = (int) Duration.between(reqVO.getStartTime(), reqVO.getEndTime()).toMinutes();
        }

        validatePhotos(reqVO.getPhotos());

        adminUserApi.validateUserList(Collections.singleton(reqVO.getUserId()));
        AdminUserRespDTO worker = adminUserApi.getUser(reqVO.getUserId());
        String userName = worker != null && StrUtil.isNotBlank(worker.getNickname()) ? worker.getNickname() : String.valueOf(reqVO.getUserId());

        BigDecimal wage = recordWageCalculator.calculate(wo.getProductId(), task.getProcedureId(), reqVO.getUserId(),
                pricingType, actualGood, workMinutes);

        RecordDO record = new RecordDO();
        record.setTaskId(task.getId());
        record.setWorkOrderId(wo.getId());
        record.setProcedureId(task.getProcedureId());
        record.setProcedureName(task.getProcedureName());
        record.setUserId(reqVO.getUserId());
        record.setUserName(userName);
        record.setPricingType(pricingType);
        record.setReportQty(rawGood);
        record.setGoodQty(actualGood);
        record.setDefectQty(defectQty);
        record.setDefectDetail(CollUtil.isEmpty(defectDetails) ? null : JSONUtil.toJsonStr(defectDetails));
        record.setStartTime(reqVO.getStartTime());
        record.setEndTime(reqVO.getEndTime());
        record.setWorkMinutes(workMinutes);
        record.setWageAmount(wage);
        record.setPhotos(toJsonOrNull(reqVO.getPhotos()));
        record.setCollectData(toJsonOrNull(reqVO.getCollectData()));
        record.setCustomFields(toJsonOrNull(reqVO.getCustomFields()));
        record.setRemark(reqVO.getRemark());
        record.setStatus(forceStatus != null ? forceStatus : 0);

        recordMapper.insert(record);

        taskMapper.incrementGoodDefectQty(task.getId(), actualGood, defectQty);
        workOrderMapper.incrementGoodDefectQty(wo.getId(), actualGood, defectQty);

        createOpLog(3, record.getId(), wo.getOrderNo(), "CREATE", null);
        fireRecordCustomEvents(record);
        return record.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRecord(RecordSaveReqVO reqVO) {
        if (reqVO.getId() == null) {
            throw invalidParamException("编辑时ID不能为空");
        }
        RecordDO db = validateRecordExists(reqVO.getId());
        if (!Objects.equals(db.getStatus(), 0)) {
            throw exception(RECORD_ALREADY_APPROVED);
        }
        TaskDO task = taskMapper.selectById(db.getTaskId());
        ProcedureDO procedure = procedureMapper.selectById(task.getProcedureId());
        assertLoginUserInProcedureAllowed(procedure);

        if (reqVO.getTaskId() != null && !Objects.equals(reqVO.getTaskId(), db.getTaskId())) {
            throw invalidParamException("不允许修改任务/工序");
        }

        BigDecimal rawGood = reqVO.getGoodQty() != null ? reqVO.getGoodQty() : BigDecimal.ZERO;
        BigDecimal defectQty = reqVO.getDefectQty() != null ? reqVO.getDefectQty() : BigDecimal.ZERO;
        if (rawGood.compareTo(BigDecimal.ZERO) <= 0 && defectQty.compareTo(BigDecimal.ZERO) <= 0) {
            throw exception(RECORD_QTY_REQUIRED);
        }
        BigDecimal ratio = task.getReportRatio() != null ? task.getReportRatio() : BigDecimal.ONE;
        BigDecimal newActualGood = rawGood.multiply(ratio).setScale(4, RoundingMode.HALF_UP);
        validateDefectDetail(defectQty, reqVO.getDefectDetail());
        List<DefectDetailVO> defectDetails = enrichDefectNames(reqVO.getDefectDetail());

        Integer pricingType = task.getPricingType();
        Integer workMinutes = null;
        if (Objects.equals(pricingType, 2)) {
            if (reqVO.getStartTime() == null || reqVO.getEndTime() == null) {
                throw invalidParamException("计时工序必须填写开始与结束时间");
            }
            if (!reqVO.getEndTime().isAfter(reqVO.getStartTime())) {
                throw exception(RECORD_TIME_INVALID);
            }
            workMinutes = (int) Duration.between(reqVO.getStartTime(), reqVO.getEndTime()).toMinutes();
        } else if (Objects.equals(pricingType, 3) && reqVO.getStartTime() != null && reqVO.getEndTime() != null) {
            if (!reqVO.getEndTime().isAfter(reqVO.getStartTime())) {
                throw exception(RECORD_TIME_INVALID);
            }
            workMinutes = (int) Duration.between(reqVO.getStartTime(), reqVO.getEndTime()).toMinutes();
        }

        validatePhotos(reqVO.getPhotos());
        WorkOrderDO wo = workOrderMapper.selectById(db.getWorkOrderId());
        BigDecimal wage = recordWageCalculator.calculate(wo.getProductId(), task.getProcedureId(), db.getUserId(),
                pricingType, newActualGood, workMinutes);

        BigDecimal goodDiff = newActualGood.subtract(db.getGoodQty() != null ? db.getGoodQty() : BigDecimal.ZERO);
        BigDecimal defectDiff = defectQty.subtract(db.getDefectQty() != null ? db.getDefectQty() : BigDecimal.ZERO);

        RecordDO patch = new RecordDO();
        patch.setId(db.getId());
        patch.setReportQty(rawGood);
        patch.setGoodQty(newActualGood);
        patch.setDefectQty(defectQty);
        patch.setDefectDetail(CollUtil.isEmpty(defectDetails) ? null : JSONUtil.toJsonStr(defectDetails));
        patch.setStartTime(reqVO.getStartTime());
        patch.setEndTime(reqVO.getEndTime());
        patch.setWorkMinutes(workMinutes);
        patch.setWageAmount(wage);
        patch.setPhotos(toJsonOrNull(reqVO.getPhotos()));
        patch.setCollectData(toJsonOrNull(reqVO.getCollectData()));
        patch.setCustomFields(toJsonOrNull(reqVO.getCustomFields()));
        patch.setRemark(reqVO.getRemark());
        recordMapper.updateById(patch);

        if (goodDiff.compareTo(BigDecimal.ZERO) != 0 || defectDiff.compareTo(BigDecimal.ZERO) != 0) {
            taskMapper.incrementGoodDefectQty(task.getId(), goodDiff, defectDiff);
            workOrderMapper.incrementGoodDefectQty(wo.getId(), goodDiff, defectDiff);
        }

        createOpLog(3, db.getId(), wo.getOrderNo(), "UPDATE", null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRecord(Long id) {
        RecordDO db = validateRecordExists(id);
        if (Objects.equals(db.getStatus(), 1)) {
            throw exception(RECORD_ALREADY_APPROVED);
        }
        TaskDO task = taskMapper.selectById(db.getTaskId());
        ProcedureDO procedure = procedureMapper.selectById(task.getProcedureId());
        assertLoginUserInProcedureAllowed(procedure);

        WorkOrderDO wo = workOrderMapper.selectById(db.getWorkOrderId());
        BigDecimal g = db.getGoodQty() != null ? db.getGoodQty() : BigDecimal.ZERO;
        BigDecimal d = db.getDefectQty() != null ? db.getDefectQty() : BigDecimal.ZERO;
        taskMapper.incrementGoodDefectQty(task.getId(), g.negate(), d.negate());
        workOrderMapper.incrementGoodDefectQty(wo.getId(), g.negate(), d.negate());

        recordMapper.deleteById(id);
        createOpLog(3, id, wo != null ? wo.getOrderNo() : "", "DELETE", "good=" + g + ",defect=" + d);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveRecord(Long id, String remark) {
        applyApprove(id, remark);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectRecord(Long id, String remark) {
        applyReject(id, remark);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelApproveRecord(Long id) {
        applyCancelApprove(id);
    }

    private void applyApprove(Long id, String remark) {
        RecordDO db = validateRecordExists(id);
        if (!Objects.equals(db.getStatus(), 0)) {
            throw exception(RECORD_ALREADY_PROCESSED);
        }
        Long loginUserId = SecurityFrameworkUtils.getLoginUserId();
        RecordDO patch = new RecordDO();
        patch.setId(id);
        patch.setStatus(1);
        patch.setApproveUserId(loginUserId);
        patch.setApproveTime(LocalDateTime.now());
        patch.setApproveRemark(remark);
        recordMapper.updateById(patch);
        createOpLog(3, id, null, "APPROVE", remark);
        RecordDO approved = recordMapper.selectById(id);
        fireRecordCustomEvents(approved);
    }

    private void applyReject(Long id, String remark) {
        RecordDO db = validateRecordExists(id);
        if (!Objects.equals(db.getStatus(), 0)) {
            throw exception(RECORD_ALREADY_PROCESSED);
        }
        Long loginUserId = SecurityFrameworkUtils.getLoginUserId();
        RecordDO patch = new RecordDO();
        patch.setId(id);
        patch.setStatus(2);
        patch.setApproveUserId(loginUserId);
        patch.setApproveTime(LocalDateTime.now());
        patch.setApproveRemark(remark);
        recordMapper.updateById(patch);
        createOpLog(3, id, null, "REJECT", remark);
    }

    private void applyCancelApprove(Long id) {
        RecordDO db = validateRecordExists(id);
        if (!Objects.equals(db.getStatus(), 1)) {
            throw exception(RECORD_ALREADY_PROCESSED);
        }
        recordMapper.update(null, new LambdaUpdateWrapper<RecordDO>()
                .eq(RecordDO::getId, id)
                .set(RecordDO::getStatus, 0)
                .set(RecordDO::getApproveUserId, null)
                .set(RecordDO::getApproveTime, null)
                .set(RecordDO::getApproveRemark, null));
        createOpLog(3, id, null, "CANCEL_APPROVE", null);
    }

    @Override
    public RecordBatchApproveResultVO batchApproveRecord(List<Long> ids) {
        RecordBatchApproveResultVO result = RecordBatchApproveResultVO.builder().build();
        if (CollUtil.isEmpty(ids)) {
            return result;
        }
        for (Long id : ids) {
            try {
                transactionTemplate.executeWithoutResult(status -> applyApprove(id, "批量审批"));
                result.setSuccessCount(result.getSuccessCount() + 1);
            } catch (Exception e) {
                result.setFailCount(result.getFailCount() + 1);
                result.getFailList().add("id=" + id + ":" + e.getMessage());
            }
        }
        return result;
    }

    @Override
    public BigDecimal calculateWagePreview(RecordSaveReqVO previewReqVO) {
        TaskDO task = taskMapper.selectById(previewReqVO.getTaskId());
        if (task == null) {
            throw exception(TASK_NOT_EXISTS);
        }
        WorkOrderDO wo = workOrderMapper.selectById(task.getWorkOrderId());
        if (wo == null) {
            throw exception(WORK_ORDER_NOT_EXISTS);
        }
        BigDecimal rawGood = previewReqVO.getGoodQty() != null ? previewReqVO.getGoodQty() : BigDecimal.ZERO;
        BigDecimal ratio = task.getReportRatio() != null ? task.getReportRatio() : BigDecimal.ONE;
        BigDecimal actualGood = rawGood.multiply(ratio).setScale(4, RoundingMode.HALF_UP);
        Integer pricingType = task.getPricingType();
        Integer workMinutes = null;
        if (previewReqVO.getStartTime() != null && previewReqVO.getEndTime() != null
                && previewReqVO.getEndTime().isAfter(previewReqVO.getStartTime())) {
            workMinutes = (int) Duration.between(previewReqVO.getStartTime(), previewReqVO.getEndTime()).toMinutes();
        }
        Long uid = previewReqVO.getUserId() != null ? previewReqVO.getUserId() : SecurityFrameworkUtils.getLoginUserId();
        return recordWageCalculator.calculate(wo.getProductId(), task.getProcedureId(), uid,
                pricingType, actualGood, workMinutes);
    }

    @Override
    public PageResult<RecordRespVO> getRecordPage(RecordPageReqVO pageReqVO) {
        PageResult<RecordDO> page = recordMapper.selectPage(pageReqVO);
        return new PageResult<>(buildRespList(page.getList()), page.getTotal());
    }

    @Override
    public RecordDetailRespVO getRecordDetail(Long id) {
        RecordDO db = validateRecordExists(id);
        WorkOrderDO wo = workOrderMapper.selectById(db.getWorkOrderId());
        RecordDetailRespVO vo = BeanUtils.toBean(db, RecordDetailRespVO.class);
        fillResp(vo, db, wo);
        if (db.getApproveUserId() != null) {
            AdminUserRespDTO u = adminUserApi.getUser(db.getApproveUserId());
            vo.setApproveUserName(u != null ? u.getNickname() : null);
        }
        return vo;
    }

    @Override
    public List<RecordRespVO> exportRecord(RecordPageReqVO pageReqVO) {
        pageReqVO.setPageSize(cn.c2p.mes.framework.common.pojo.PageParam.PAGE_SIZE_NONE);
        return getRecordPage(pageReqVO).getList();
    }

    @Override
    public RecordImportResultVO batchImportRecord(List<RecordImportRowVO> rows) {
        int ok = 0;
        int fail = 0;
        List<String> fails = new ArrayList<>();
        if (CollUtil.isEmpty(rows)) {
            return RecordImportResultVO.builder().successCount(0).failCount(0).failList(fails).build();
        }
        int line = 1;
        for (RecordImportRowVO row : rows) {
            try {
                WorkOrderDO wo = workOrderMapper.selectByOrderNo(row.getOrderNo().trim());
                if (wo == null) {
                    throw invalidParamException("工单[{}]不存在", row.getOrderNo());
                }
                if (!Objects.equals(wo.getStatus(), 1)) {
                    throw invalidParamException("工单[{}]不是执行中状态", row.getOrderNo());
                }
                TaskDO task = taskMapper.selectByWorkOrderIdAndProcedureName(wo.getId(), row.getProcedureName().trim());
                if (task == null) {
                    throw invalidParamException("工单[{}]中不存在工序[{}]", row.getOrderNo(), row.getProcedureName());
                }
                AdminUserRespDTO user = adminUserApi.getUserByUsername(row.getUsername().trim());
                if (user == null) {
                    throw invalidParamException("用户账号[{}]不存在", row.getUsername());
                }
                adminUserApi.validateUserList(Collections.singleton(user.getId()));

                BigDecimal g = row.getGoodQty() != null ? row.getGoodQty() : BigDecimal.ZERO;
                BigDecimal d = row.getDefectQty() != null ? row.getDefectQty() : BigDecimal.ZERO;
                if (g.compareTo(BigDecimal.ZERO) <= 0 && d.compareTo(BigDecimal.ZERO) <= 0) {
                    throw invalidParamException("良品数与不良品数至少填写一个");
                }

                RecordSaveReqVO req = new RecordSaveReqVO();
                req.setTaskId(task.getId());
                req.setUserId(user.getId());
                req.setGoodQty(row.getGoodQty());
                req.setDefectQty(row.getDefectQty());
                req.setStartTime(row.getStartTime());
                req.setEndTime(row.getEndTime());
                req.setRemark(row.getRemark());

                transactionTemplate.executeWithoutResult(status -> insertRecord(req, true, 1));
                ok++;
            } catch (Exception e) {
                fail++;
                fails.add("第" + line + "行：" + e.getMessage());
            }
            line++;
        }
        return RecordImportResultVO.builder().successCount(ok).failCount(fail).failList(fails).build();
    }

    @Override
    public PageResult<RecordRespVO> getMyRecordPage(RecordPageReqVO pageReqVO, Long loginUserId) {
        pageReqVO.setUserId(loginUserId);
        return getRecordPage(pageReqVO);
    }

    private RecordDO validateRecordExists(Long id) {
        RecordDO r = recordMapper.selectById(id);
        if (r == null) {
            throw exception(RECORD_NOT_EXISTS);
        }
        return r;
    }

    private boolean isLightAdmin() {
        return securityFrameworkService.hasAnyRoles("super_admin", "tenant_admin");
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

    private void assertCreateReporterPermission(ProcedureDO proc, Long workerUserId, boolean importMode, boolean appMode) {
        if (importMode) {
            return;
        }
        if (isUserAllowedOnProcedure(proc, workerUserId)) {
            return;
        }
        if (!appMode && isLightAdmin()) {
            return;
        }
        throw exception(RECORD_NO_PERMISSION);
    }

    private void assertLoginUserInProcedureAllowed(ProcedureDO procedure) {
        Long loginId = SecurityFrameworkUtils.getLoginUserId();
        if (loginId == null) {
            throw exception(FORBIDDEN);
        }
        if (!isUserAllowedOnProcedure(procedure, loginId)) {
            throw exception(RECORD_NO_PERMISSION);
        }
    }

    private static void validateDefectDetail(BigDecimal defectQty, List<DefectDetailVO> details) {
        if (defectQty == null || defectQty.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        if (CollUtil.isEmpty(details)) {
            return;
        }
        BigDecimal sum = details.stream()
                .map(DefectDetailVO::getQty)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (sum.compareTo(defectQty) != 0) {
            throw invalidParamException("不良品明细数量之和必须等于不良品总数");
        }
    }

    private List<DefectDetailVO> enrichDefectNames(List<DefectDetailVO> details) {
        if (CollUtil.isEmpty(details)) {
            return details;
        }
        for (DefectDetailVO d : details) {
            if (d.getItemId() == null) {
                continue;
            }
            DefectItemDO item = defectItemMapper.selectById(d.getItemId());
            if (item != null) {
                d.setItemName(item.getName());
            }
        }
        return details;
    }

    private static void validatePhotos(List<String> photos) {
        if (CollUtil.isEmpty(photos)) {
            return;
        }
        if (photos.size() > MAX_PHOTOS) {
            throw invalidParamException("照片最多{}张", MAX_PHOTOS);
        }
    }

    private static String toJsonOrNull(Object o) {
        if (o == null) {
            return null;
        }
        if (o instanceof List<?> list && list.isEmpty()) {
            return null;
        }
        if (o instanceof Map<?, ?> map && map.isEmpty()) {
            return null;
        }
        return JSONUtil.toJsonStr(o);
    }

    private List<RecordRespVO> buildRespList(List<RecordDO> list) {
        if (CollUtil.isEmpty(list)) {
            return Collections.emptyList();
        }
        Set<Long> woIds = CollectionUtils.convertSet(list, RecordDO::getWorkOrderId);
        List<WorkOrderDO> wos = workOrderMapper.selectBatchIds(woIds);
        Map<Long, WorkOrderDO> woMap = CollectionUtils.convertMap(wos, WorkOrderDO::getId);
        return list.stream().map(r -> {
            RecordRespVO vo = BeanUtils.toBean(r, RecordRespVO.class);
            fillResp(vo, r, woMap.get(r.getWorkOrderId()));
            return vo;
        }).collect(Collectors.toList());
    }

    private static void fillResp(RecordRespVO vo, RecordDO r, WorkOrderDO wo) {
        if (wo != null) {
            vo.setWorkOrderNo(wo.getOrderNo());
            vo.setProductName(wo.getProductName());
        }
        vo.setWorkHoursDisplay(formatWorkHours(r.getWorkMinutes()));
        vo.setPricingTypeName(pricingTypeName(r.getPricingType()));
        vo.setStatusName(recordStatusName(r.getStatus()));
    }

    private static String formatWorkHours(Integer minutes) {
        if (minutes == null || minutes <= 0) {
            return "";
        }
        int h = minutes / 60;
        int m = minutes % 60;
        if (h > 0 && m > 0) {
            return h + "小时" + m + "分";
        }
        if (h > 0) {
            return h + "小时";
        }
        return m + "分";
    }

    private static String pricingTypeName(Integer t) {
        if (t == null) {
            return "";
        }
        return switch (t) {
            case 1 -> "计件";
            case 2 -> "计时";
            case 3 -> "混合";
            default -> String.valueOf(t);
        };
    }

    private static String recordStatusName(Integer s) {
        if (s == null) {
            return "";
        }
        return switch (s) {
            case 0 -> "待审批";
            case 1 -> "已通过";
            case 2 -> "已驳回";
            default -> String.valueOf(s);
        };
    }

    /**
     * 报工创建 / 审批通过后触发「报工」自定义事件（见 mes_custom_event.trigger_form = record）
     */
    private void fireRecordCustomEvents(RecordDO record) {
        if (record == null || record.getId() == null) {
            return;
        }
        Map<String, Object> ctx = new HashMap<>(16);
        ctx.put("record_id", record.getId());
        ctx.put("task_id", record.getTaskId());
        ctx.put("work_order_id", record.getWorkOrderId());
        ctx.put("procedure_id", record.getProcedureId());
        ctx.put("procedure_name", record.getProcedureName());
        ctx.put("status", record.getStatus());
        ctx.put("good_qty", record.getGoodQty());
        ctx.put("defect_qty", record.getDefectQty());
        ctx.put("user_id", record.getUserId());
        ctx.put("user_name", record.getUserName());
        customEventService.triggerEvents("record", record.getId(), ctx);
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
}
