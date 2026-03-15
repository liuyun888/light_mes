package cn.c2p.mes.module.mes.service.task;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.mes.controller.admin.task.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.task.TaskDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 工序任务（工单下每道工序对应一条记录） Service 接口
 *
 * @author QQ
 */
public interface TaskService {

    /**
     * 创建工序任务（工单下每道工序对应一条记录）
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createTask(@Valid TaskSaveReqVO createReqVO);

    /**
     * 更新工序任务（工单下每道工序对应一条记录）
     *
     * @param updateReqVO 更新信息
     */
    void updateTask(@Valid TaskSaveReqVO updateReqVO);

    /**
     * 删除工序任务（工单下每道工序对应一条记录）
     *
     * @param id 编号
     */
    void deleteTask(Long id);

    /**
     * 获得工序任务（工单下每道工序对应一条记录）
     *
     * @param id 编号
     * @return 工序任务（工单下每道工序对应一条记录）
     */
    TaskDO getTask(Long id);

    /**
     * 获得工序任务（工单下每道工序对应一条记录）分页
     *
     * @param pageReqVO 分页查询
     * @return 工序任务（工单下每道工序对应一条记录）分页
     */
    PageResult<TaskDO> getTaskPage(TaskPageReqVO pageReqVO);

}