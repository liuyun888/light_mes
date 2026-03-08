package cn.c2p.mes.module.backend.service.worktask;

import cn.c2p.mes.framework.security.core.util.SecurityFrameworkUtils;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.c2p.mes.module.backend.controller.admin.worktask.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.worktask.WorkTaskDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.backend.dal.mysql.workorder.WorkOrderMapper;
import cn.c2p.mes.module.backend.dal.mysql.worktask.WorkTaskMapper;
import cn.c2p.mes.module.backend.controller.admin.worktask.vo.TaskReceiverRespVO;
import cn.c2p.mes.module.backend.controller.admin.worktask.vo.WorkTaskRespVO;
import cn.c2p.mes.module.backend.dal.dataobject.userinfo.UserInfoDO;
import cn.c2p.mes.module.backend.dal.dataobject.workorder.WorkOrderDO;
import cn.c2p.mes.module.backend.dal.mysql.userinfo.UserInfoMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.WORK_TASK_NOT_EXISTS;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.WORK_TASK_STATUS_NOT_DRAFT;

/**
 * 轻MES-任务 Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class WorkTaskServiceImpl implements WorkTaskService {

    @Resource
    private WorkTaskMapper workTaskMapper;

    @Resource
    private WorkOrderMapper workOrderMapper;

    @Resource
    private UserInfoMapper userInfoMapper;

    @Override
    public Long createWorkTask(WorkTaskSaveReqVO createReqVO) {
        // 插入，新建任务固定为草稿状态
        WorkTaskDO workTask = BeanUtils.toBean(createReqVO, WorkTaskDO.class);
        workTask.setStatus(0);
        // 发布企业：优先使用表单选择的部门ID，未选时再使用当前登录用户部门
        if (workTask.getDeptId() == null) {
            Long loginDeptId = SecurityFrameworkUtils.getLoginUserDeptId();
            if (loginDeptId != null) {
                workTask.setDeptId(loginDeptId);
            }
        }
        workTaskMapper.insert(workTask);
        // 返回
        return workTask.getId();
    }

    @Override
    public void updateWorkTask(WorkTaskSaveReqVO updateReqVO) {
        // 校验存在
        validateWorkTaskExists(updateReqVO.getId());
        // 更新（编辑不允许修改状态，状态仅通过审核接口变更）
        WorkTaskDO updateObj = BeanUtils.toBean(updateReqVO, WorkTaskDO.class);
        updateObj.setStatus(null);
        workTaskMapper.updateById(updateObj);
    }

    @Override
    public void deleteWorkTask(Long id) {
        // 校验存在
        validateWorkTaskExists(id);
        // 删除
        workTaskMapper.deleteById(id);
    }

    private void validateWorkTaskExists(Long id) {
        if (workTaskMapper.selectById(id) == null) {
            throw exception(WORK_TASK_NOT_EXISTS);
        }
    }

    @Override
    public WorkTaskDO getWorkTask(Long id) {
        return workTaskMapper.selectById(id);
    }

    @Override
    public PageResult<WorkTaskDO> getWorkTaskPage(WorkTaskPageReqVO pageReqVO) {
        return workTaskMapper.selectPage(pageReqVO);
    }

    @Override
    public PageResult<WorkTaskRespVO> getWorkTaskPageWithReceivedNum(WorkTaskPageReqVO pageReqVO) {
        PageResult<WorkTaskDO> pageResult = workTaskMapper.selectPage(pageReqVO);
        List<WorkTaskDO> list = pageResult.getList();
        if (list.isEmpty()) {
            return PageResult.empty();
        }
        List<Long> taskIds = list.stream().map(WorkTaskDO::getId).collect(java.util.stream.Collectors.toList());
        Map<Long, Long> receivedCountMap = new java.util.HashMap<>();
        for (Long taskId : taskIds) {
            receivedCountMap.put(taskId, workOrderMapper.selectCountByTaskId(taskId));
        }
        List<WorkTaskRespVO> respList = list.stream().map(task -> {
            WorkTaskRespVO vo = BeanUtils.toBean(task, WorkTaskRespVO.class);
            vo.setReceivedNum(receivedCountMap.getOrDefault(task.getId(), 0L).intValue());
            return vo;
        }).collect(java.util.stream.Collectors.toList());
        return new PageResult<>(respList, pageResult.getTotal());
    }

    @Override
    public List<TaskReceiverRespVO> getTaskReceivers(Long taskId) {
        validateWorkTaskExists(taskId);
        List<WorkOrderDO> orders = workOrderMapper.selectList(
                new cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX<WorkOrderDO>()
                        .eq(WorkOrderDO::getTaskId, taskId)
                        .orderByDesc(WorkOrderDO::getReceiveTime));
        if (orders.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> userIds = orders.stream().map(WorkOrderDO::getUserId).distinct().collect(java.util.stream.Collectors.toList());
        Map<Long, UserInfoDO> userMap = new java.util.HashMap<>();
        for (Long uid : userIds) {
            UserInfoDO u = userInfoMapper.selectById(uid);
            if (u != null) userMap.put(uid, u);
        }
        return orders.stream().map(order -> {
            TaskReceiverRespVO vo = new TaskReceiverRespVO();
            vo.setOrderId(order.getId());
            vo.setUserId(order.getUserId());
            vo.setReceiveTime(order.getReceiveTime());
            UserInfoDO user = userMap.get(order.getUserId());
            vo.setRealName(user != null ? user.getRealName() : null);
            vo.setMobile(user != null ? user.getMobile() : null);
            return vo;
        }).collect(java.util.stream.Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditWorkTask(Long id, Integer status) {
        WorkTaskDO task = workTaskMapper.selectById(id);
        if (task == null) {
            throw exception(WORK_TASK_NOT_EXISTS);
        }
        if (task.getStatus() != null && task.getStatus() != 0) {
            throw exception(WORK_TASK_STATUS_NOT_DRAFT);
        }
        if (status == null || (status != 1 && status != 3)) {
            throw exception(WORK_TASK_STATUS_NOT_DRAFT);
        }
        WorkTaskDO update = new WorkTaskDO();
        update.setId(id);
        update.setStatus(status);
        workTaskMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateStatus(List<Long> ids, Integer status) {
        if (ids == null || ids.isEmpty() || status == null || (status != 2 && status != 3)) {
            return;
        }
        for (Long id : ids) {
            validateWorkTaskExists(id);
        }
        for (Long id : ids) {
            WorkTaskDO update = new WorkTaskDO();
            update.setId(id);
            update.setStatus(status);
            workTaskMapper.updateById(update);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchAudit(List<Long> ids, Integer status) {
        if (ids == null || ids.isEmpty() || status == null || (status != 1 && status != 3)) {
            return;
        }
        for (Long id : ids) {
            auditWorkTask(id, status);
        }
    }

}