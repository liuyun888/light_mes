package cn.c2p.mes.module.mes.service.task;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.util.collection.CollectionUtils;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.framework.security.core.LoginUser;
import cn.c2p.mes.framework.security.core.util.SecurityFrameworkUtils;
import cn.c2p.mes.module.mes.controller.admin.operationlog.vo.OperationLogSaveReqVO;
import cn.c2p.mes.module.mes.controller.admin.task.vo.*;
import cn.c2p.mes.module.mes.controller.app.task.vo.AppMyTaskPageReqVO;
import cn.c2p.mes.module.mes.controller.app.task.vo.AppTaskDetailRespVO;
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
import cn.c2p.mes.module.mes.service.operationlog.OperationLogService;
import cn.c2p.mes.module.system.api.notify.NotifyMessageSendApi;
import cn.c2p.mes.module.system.api.notify.dto.NotifySendSingleToUserReqDTO;
import cn.c2p.mes.module.system.api.user.AdminUserApi;
import cn.c2p.mes.module.system.api.user.dto.AdminUserRespDTO;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static cn.c2p.mes.framework.common.exception.enums.GlobalErrorCodeConstants.BAD_REQUEST;
import static cn.c2p.mes.framework.common.exception.enums.GlobalErrorCodeConstants.FORBIDDEN;
import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 工序任务 Service 实现
 */
@Slf4j
@Service
@Validated
public class TaskServiceImpl implements TaskService {

    /** 任务分配站内信模板（system_notify_template.code），空则不发 */
    @Value("${mes.notify.task-assign-template-code:}")
    private String taskAssignNotifyTemplateCode;

    @Resource
    private TaskMapper taskMapper;
    @Resource
    private WorkOrderMapper workOrderMapper;
    @Resource
    private ProcedureMapper procedureMapper;
    @Resource
    private DefectItemMapper defectItemMapper;
    @Resource
    private RecordMapper recordMapper;
    @Resource
    private AdminUserApi adminUserApi;
    @Resource
    private OperationLogService operationLogService;
    @Resource
    private NotifyMessageSendApi notifyMessageSendApi;

    @Override
    public Long createTask(TaskSaveReqVO createReqVO) {
        TaskDO task = BeanUtils.toBean(createReqVO, TaskDO.class);
        taskMapper.insert(task);
        return task.getId();
    }

    @Override
    public void updateTask(TaskSaveReqVO updateReqVO) {
        validateTaskExists(updateReqVO.getId());
        TaskDO updateObj = BeanUtils.toBean(updateReqVO, TaskDO.class);
        taskMapper.updateById(updateObj);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTask(TaskUpdateReqVO reqVO) {
        TaskDO task = validateTaskExists(reqVO.getId());
        WorkOrderDO wo = validateWorkOrderExists(task.getWorkOrderId());
        if (Objects.equals(wo.getStatus(), 3)) {
            throw exception(WORK_ORDER_STATUS_ERROR);
        }
        boolean any = reqVO.getReportRatio() != null || reqVO.getPlanQty() != null
                || reqVO.getPlanStart() != null || reqVO.getPlanEnd() != null;
        if (!any) {
            throw exception(BAD_REQUEST);
        }
        if (reqVO.getPlanStart() != null && reqVO.getPlanEnd() != null
                && reqVO.getPlanEnd().isBefore(reqVO.getPlanStart())) {
            throw exception(WORK_ORDER_DATE_INVALID);
        }

        TaskDO patch = new TaskDO();
        patch.setId(reqVO.getId());
        if (reqVO.getReportRatio() != null) {
            patch.setReportRatio(reqVO.getReportRatio());
        }
        if (reqVO.getPlanQty() != null) {
            patch.setPlanQty(reqVO.getPlanQty());
        }
        if (reqVO.getPlanStart() != null) {
            patch.setPlanStart(reqVO.getPlanStart());
        }
        if (reqVO.getPlanEnd() != null) {
            patch.setPlanEnd(reqVO.getPlanEnd());
        }
        taskMapper.updateById(patch);

        createOpLog(2, task.getId(), wo.getOrderNo(), "UPDATE", buildUpdateContent(reqVO));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTask(Long id) {
        TaskDO task = validateTaskExists(id);
        if (recordMapper.selectCountByTaskId(id) > 0) {
            throw exception(TASK_HAS_RECORDS);
        }
        WorkOrderDO wo = workOrderMapper.selectById(task.getWorkOrderId());
        if (wo != null) {
            Integer st = wo.getStatus();
            if (st != null && (st == 2 || st == 3)) {
                throw exception(WORK_ORDER_STATUS_ERROR);
            }
        }
        taskMapper.deleteById(id);
        String bizNo = wo != null ? wo.getOrderNo() : String.valueOf(task.getWorkOrderId());
        createOpLog(2, id, bizNo, "DELETE", task.getProcedureName());
    }

    private TaskDO validateTaskExists(Long id) {
        TaskDO task = taskMapper.selectById(id);
        if (task == null) {
            throw exception(TASK_NOT_EXISTS);
        }
        return task;
    }

    private WorkOrderDO validateWorkOrderExists(Long id) {
        WorkOrderDO wo = workOrderMapper.selectById(id);
        if (wo == null) {
            throw exception(WORK_ORDER_NOT_EXISTS);
        }
        return wo;
    }

    @Override
    public TaskDO getTask(Long id) {
        return taskMapper.selectById(id);
    }

    @Override
    public PageResult<TaskRespVO> getTaskPage(TaskPageReqVO pageReqVO) {
        PageResult<TaskDO> page = taskMapper.selectPage(pageReqVO);
        return new PageResult<>(buildTaskRespList(page.getList()), page.getTotal());
    }

    @Override
    public TaskDetailRespVO getTaskDetail(Long id) {
        TaskDO task = validateTaskExists(id);
        WorkOrderDO wo = workOrderMapper.selectById(task.getWorkOrderId());
        TaskDetailRespVO vo = BeanUtils.toBean(task, TaskDetailRespVO.class);
        fillTaskResp(vo, task, wo);
        vo.setRecordCount(recordMapper.selectCountByTaskId(id));
        return vo;
    }

    @Override
    public TaskDetailRespVO getAppTaskDetail(Long id, Long loginUserId) {
        if (loginUserId == null) {
            throw exception(FORBIDDEN);
        }
        TaskDO task = validateTaskExists(id);
        ProcedureDO procedure = procedureMapper.selectById(task.getProcedureId());
        if (!assigneeContains(task.getAssigneeIds(), loginUserId) && !isUserAllowedOnProcedure(procedure, loginUserId)) {
            throw exception(FORBIDDEN);
        }
        WorkOrderDO wo = workOrderMapper.selectById(task.getWorkOrderId());
        TaskDetailRespVO vo = BeanUtils.toBean(task, TaskDetailRespVO.class);
        fillTaskResp(vo, task, wo);
        vo.setRecordCount(recordMapper.selectCountByTaskId(id));
        return vo;
    }

    @Override
    public PageResult<TaskRespVO> getMyTaskPage(AppMyTaskPageReqVO reqVO, Long loginUserId) {
        if (loginUserId == null) {
            throw exception(FORBIDDEN);
        }
        PageResult<TaskDO> page = taskMapper.selectMyTaskPage(loginUserId, reqVO.getStatus(), reqVO.getProcedureName(), reqVO);
        return new PageResult<>(buildTaskRespList(page.getList()), page.getTotal());
    }

    @Override
    public AppTaskDetailRespVO getAppTaskDetailFull(Long id, Long loginUserId) {
        TaskDetailRespVO base = getAppTaskDetail(id, loginUserId);
        AppTaskDetailRespVO vo = BeanUtils.toBean(base, AppTaskDetailRespVO.class);
        TaskDO task = validateTaskExists(id);
        ProcedureDO procedure = procedureMapper.selectById(task.getProcedureId());
        if (procedure != null) {
            vo.setGuideContent(procedure.getGuideContent());
            vo.setGuideImages(parseStringList(procedure.getGuideImages()));
            vo.setCollectFields(parseCollectFields(procedure.getCollectFields()));
            vo.setDefectItems(loadDefectItems(procedure.getDefectItemIds()));
        } else {
            vo.setGuideImages(Collections.emptyList());
            vo.setCollectFields(Collections.emptyList());
            vo.setDefectItems(Collections.emptyList());
        }
        List<RecordDO> recent = recordMapper.selectRecentByTaskAndUser(id, loginUserId, 5);
        vo.setRecentRecords(recent.stream().map(r -> {
            AppTaskDetailRespVO.AppRecordMiniVO m = new AppTaskDetailRespVO.AppRecordMiniVO();
            m.setId(r.getId());
            m.setCreateTime(r.getCreateTime());
            m.setGoodQty(r.getGoodQty());
            m.setDefectQty(r.getDefectQty());
            return m;
        }).collect(Collectors.toList()));
        return vo;
    }

    private List<AppTaskDetailRespVO.AppDefectItemSimpleVO> loadDefectItems(String defectItemIdsJson) {
        if (StrUtil.isBlank(defectItemIdsJson)) {
            return Collections.emptyList();
        }
        try {
            List<Long> ids = JSONUtil.parseArray(defectItemIdsJson).toList(Long.class);
            List<AppTaskDetailRespVO.AppDefectItemSimpleVO> out = new ArrayList<>();
            for (Long did : ids) {
                DefectItemDO di = defectItemMapper.selectById(did);
                if (di == null) {
                    continue;
                }
                AppTaskDetailRespVO.AppDefectItemSimpleVO s = new AppTaskDetailRespVO.AppDefectItemSimpleVO();
                s.setId(di.getId());
                s.setName(di.getName());
                out.add(s);
            }
            return out;
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private static List<String> parseStringList(String json) {
        if (StrUtil.isBlank(json)) {
            return Collections.emptyList();
        }
        try {
            return JSONUtil.parseArray(json).toList(String.class);
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private static List<Map<String, Object>> parseCollectFields(String json) {
        if (StrUtil.isBlank(json)) {
            return Collections.emptyList();
        }
        try {
            cn.hutool.json.JSONArray arr = JSONUtil.parseArray(json);
            List<Map<String, Object>> out = new ArrayList<>();
            for (int i = 0; i < arr.size(); i++) {
                Object o = arr.get(i);
                if (o instanceof Map<?, ?> m) {
                    Map<String, Object> mm = new LinkedHashMap<>();
                    for (Map.Entry<?, ?> e : m.entrySet()) {
                        mm.put(String.valueOf(e.getKey()), e.getValue());
                    }
                    out.add(mm);
                } else if (o instanceof cn.hutool.json.JSONObject jo) {
                    out.add(jo);
                }
            }
            return out;
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignTask(TaskAssignReqVO reqVO) {
        TaskDO task = validateTaskExists(reqVO.getTaskId());
        WorkOrderDO wo = validateWorkOrderExists(task.getWorkOrderId());
        if (!Objects.equals(wo.getStatus(), 1)) {
            throw exception(TASK_ASSIGN_NOT_ALLOWED);
        }
        adminUserApi.validateUserList(reqVO.getUserIds());
        ProcedureDO procedure = procedureMapper.selectById(task.getProcedureId());
        if (procedure == null) {
            throw exception(PROCEDURE_NOT_EXISTS);
        }
        List<AdminUserRespDTO> users = adminUserApi.getUserList(reqVO.getUserIds());
        Map<Long, AdminUserRespDTO> userMap = CollectionUtils.convertMap(users, AdminUserRespDTO::getId);
        for (Long uid : reqVO.getUserIds()) {
            if (!isUserAllowedOnProcedure(procedure, uid)) {
                AdminUserRespDTO u = userMap.get(uid);
                String name = u != null && StrUtil.isNotBlank(u.getNickname()) ? u.getNickname() : String.valueOf(uid);
                throw exception(TASK_ASSIGN_USER_NO_PERMISSION, name);
            }
        }
        List<Long> oldAssignees = parseAssigneeIds(task.getAssigneeIds());
        Set<Long> oldSet = new HashSet<>(oldAssignees);
        String json = JSONUtil.toJsonStr(reqVO.getUserIds());
        TaskDO patch = new TaskDO();
        patch.setId(task.getId());
        patch.setAssigneeIds(json);
        taskMapper.updateById(patch);
        for (Long newAssigneeId : reqVO.getUserIds()) {
            if (!oldSet.contains(newAssigneeId)) {
                sendTaskAssignInbox(newAssigneeId, wo, procedure, task);
            }
        }
        createOpLog(2, task.getId(), wo.getOrderNo(), "ASSIGN", json);
    }

    /**
     * 给新指派人发站内信：先在「系统通知模板」中新增模板，code 与 mes.notify.task-assign-template-code 一致；
     * 模板占位符与参数键一致：workOrderNo、productName、procedureName、taskId。
     */
    private void sendTaskAssignInbox(Long userId, WorkOrderDO wo, ProcedureDO procedure, TaskDO task) {
        if (StrUtil.isBlank(taskAssignNotifyTemplateCode)) {
            return;
        }
        try {
            Map<String, Object> templateParams = new HashMap<>(8);
            templateParams.put("workOrderNo", wo.getOrderNo());
            templateParams.put("productName", StrUtil.nullToDefault(wo.getProductName(), ""));
            templateParams.put("procedureName", StrUtil.nullToDefault(procedure.getName(), ""));
            templateParams.put("taskId", task.getId());
            NotifySendSingleToUserReqDTO req = new NotifySendSingleToUserReqDTO();
            req.setUserId(userId);
            req.setTemplateCode(taskAssignNotifyTemplateCode);
            req.setTemplateParams(templateParams);
            notifyMessageSendApi.sendSingleMessageToAdmin(req);
        } catch (Exception e) {
            log.warn("[TaskAssign] inbox notify failed userId={} taskId={} : {}", userId, task.getId(), e.getMessage());
        }
    }

    @Override
    public List<TaskRespVO> getMyTasks(Long userId, Integer status) {
        if (userId == null) {
            return Collections.emptyList();
        }
        List<TaskDO> list = taskMapper.selectMyTasks(userId, status);
        return buildTaskRespList(list);
    }

    @Override
    public List<TaskRespVO> getTasksByWorkOrder(Long workOrderId) {
        List<TaskDO> list = taskMapper.selectListByWorkOrderId(workOrderId);
        return buildTaskRespList(list);
    }

    private List<TaskRespVO> buildTaskRespList(List<TaskDO> tasks) {
        if (CollUtil.isEmpty(tasks)) {
            return Collections.emptyList();
        }
        Set<Long> woIds = CollectionUtils.convertSet(tasks, TaskDO::getWorkOrderId);
        List<WorkOrderDO> wos = workOrderMapper.selectBatchIds(woIds);
        Map<Long, WorkOrderDO> woMap = CollectionUtils.convertMap(wos, WorkOrderDO::getId);

        Set<Long> allUserIds = new HashSet<>();
        for (TaskDO t : tasks) {
            allUserIds.addAll(parseAssigneeIds(t.getAssigneeIds()));
        }
        Map<Long, AdminUserRespDTO> userMap = Collections.emptyMap();
        if (CollUtil.isNotEmpty(allUserIds)) {
            List<AdminUserRespDTO> users = adminUserApi.getUserList(allUserIds);
            userMap = CollectionUtils.convertMap(users, AdminUserRespDTO::getId);
        }

        Map<Long, AdminUserRespDTO> finalUserMap = userMap;
        return tasks.stream().map(t -> {
            TaskRespVO vo = BeanUtils.toBean(t, TaskRespVO.class);
            fillTaskResp(vo, t, woMap.get(t.getWorkOrderId()), finalUserMap);
            return vo;
        }).collect(Collectors.toList());
    }

    private void fillTaskResp(TaskRespVO vo, TaskDO task, WorkOrderDO wo) {
        Map<Long, AdminUserRespDTO> userMap = Collections.emptyMap();
        if (task.getAssigneeIds() != null) {
            Set<Long> ids = new HashSet<>(parseAssigneeIds(task.getAssigneeIds()));
            if (CollUtil.isNotEmpty(ids)) {
                List<AdminUserRespDTO> users = adminUserApi.getUserList(ids);
                userMap = CollectionUtils.convertMap(users, AdminUserRespDTO::getId);
            }
        }
        fillTaskResp(vo, task, wo, userMap);
    }

    private void fillTaskResp(TaskRespVO vo, TaskDO task, WorkOrderDO wo, Map<Long, AdminUserRespDTO> userMap) {
        if (wo != null) {
            vo.setWorkOrderNo(wo.getOrderNo());
            vo.setProductName(wo.getProductName());
            vo.setOrderStatus(wo.getStatus());
        }
        vo.setStatusName(statusName(task.getStatus()));
        vo.setProgressPercent(calcProgressPercent(task));
        List<Long> assigneeIdList = parseAssigneeIds(task.getAssigneeIds());
        if (CollUtil.isEmpty(assigneeIdList)) {
            vo.setAssigneeNames("");
        } else {
            List<String> names = new ArrayList<>();
            for (Long uid : assigneeIdList) {
                AdminUserRespDTO u = userMap.get(uid);
                names.add(u != null && StrUtil.isNotBlank(u.getNickname()) ? u.getNickname() : String.valueOf(uid));
            }
            vo.setAssigneeNames(String.join(",", names));
        }
    }

    private static String buildUpdateContent(TaskUpdateReqVO reqVO) {
        StringBuilder sb = new StringBuilder();
        if (reqVO.getReportRatio() != null) {
            sb.append("reportRatio=").append(reqVO.getReportRatio()).append("; ");
        }
        if (reqVO.getPlanQty() != null) {
            sb.append("planQty=").append(reqVO.getPlanQty()).append("; ");
        }
        if (reqVO.getPlanStart() != null) {
            sb.append("planStart=").append(reqVO.getPlanStart()).append("; ");
        }
        if (reqVO.getPlanEnd() != null) {
            sb.append("planEnd=").append(reqVO.getPlanEnd()).append("; ");
        }
        return sb.toString();
    }

    private static String statusName(Integer status) {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case 0 -> "未开始";
            case 1 -> "执行中";
            case 2 -> "已结束";
            default -> String.valueOf(status);
        };
    }

    private static BigDecimal calcProgressPercent(TaskDO task) {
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
        return parseAssigneeIds(assigneeIdsJson).contains(userId);
    }

    /**
     * allowed_users 为空或未配置有效列表时，不限制分配对象
     */
    private static boolean isUserAllowedOnProcedure(ProcedureDO procedure, Long userId) {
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
