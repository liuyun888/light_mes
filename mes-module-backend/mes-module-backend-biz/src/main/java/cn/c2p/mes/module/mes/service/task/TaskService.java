package cn.c2p.mes.module.mes.service.task;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.mes.controller.admin.task.vo.*;
import cn.c2p.mes.module.mes.controller.app.task.vo.AppMyTaskPageReqVO;
import cn.c2p.mes.module.mes.controller.app.task.vo.AppTaskDetailRespVO;
import cn.c2p.mes.module.mes.dal.dataobject.task.TaskDO;
import cn.c2p.mes.framework.common.pojo.PageResult;

/**
 * 工序任务（工单下每道工序对应一条记录） Service 接口
 *
 * @author QQ
 */
public interface TaskService {

    Long createTask(@Valid TaskSaveReqVO createReqVO);

    void updateTask(@Valid TaskSaveReqVO updateReqVO);

    /**
     * 编辑任务（配比/计划数/计划时间）
     */
    void updateTask(@Valid TaskUpdateReqVO updateReqVO);

    void deleteTask(Long id);

    TaskDO getTask(Long id);

    PageResult<TaskRespVO> getTaskPage(TaskPageReqVO pageReqVO);

    TaskDetailRespVO getTaskDetail(Long id);

    /**
     * 小程序端：校验当前用户为被指派人后返回详情
     */
    TaskDetailRespVO getAppTaskDetail(Long id, Long loginUserId);

    void assignTask(@Valid TaskAssignReqVO reqVO);

    List<TaskRespVO> getMyTasks(Long userId, Integer status);

    List<TaskRespVO> getTasksByWorkOrder(Long workOrderId);

    /**
     * 小程序：我的任务分页
     */
    PageResult<TaskRespVO> getMyTaskPage(AppMyTaskPageReqVO reqVO, Long loginUserId);

    /**
     * 小程序：任务详情（含不良项、采集字段、指导书、最近报工）
     */
    AppTaskDetailRespVO getAppTaskDetailFull(Long id, Long loginUserId);

}
