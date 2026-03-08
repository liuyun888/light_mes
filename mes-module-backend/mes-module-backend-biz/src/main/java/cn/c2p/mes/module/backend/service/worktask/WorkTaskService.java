package cn.c2p.mes.module.backend.service.worktask;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.backend.controller.admin.worktask.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.worktask.WorkTaskDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 轻MES-任务 Service 接口
 *
 * @author QQ
 */
public interface WorkTaskService {

    /**
     * 创建轻MES-任务
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createWorkTask(@Valid WorkTaskSaveReqVO createReqVO);

    /**
     * 更新轻MES-任务
     *
     * @param updateReqVO 更新信息
     */
    void updateWorkTask(@Valid WorkTaskSaveReqVO updateReqVO);

    /**
     * 删除轻MES-任务
     *
     * @param id 编号
     */
    void deleteWorkTask(Long id);

    /**
     * 获得轻MES-任务
     *
     * @param id 编号
     * @return 轻MES-任务
     */
    WorkTaskDO getWorkTask(Long id);

    /**
     * 获得轻MES-任务分页
     *
     * @param pageReqVO 分页查询
     * @return 轻MES-任务分页
     */
    PageResult<WorkTaskDO> getWorkTaskPage(WorkTaskPageReqVO pageReqVO);

    /**
     * 获得轻MES-任务分页（含已领取数量）
     */
    PageResult<WorkTaskRespVO> getWorkTaskPageWithReceivedNum(WorkTaskPageReqVO pageReqVO);

    /**
     * 获取任务领取人列表
     *
     * @param taskId 任务ID
     * @return 领取人列表（含姓名、手机号、领取时间）
     */
    List<TaskReceiverRespVO> getTaskReceivers(Long taskId);

    /**
     * 审核任务（仅草稿可审核：审核通过=1，已关闭=3）
     *
     * @param id     任务ID
     * @param status 目标状态 1-已发布 3-已关闭
     */
    void auditWorkTask(Long id, Integer status);

    /**
     * 批量更新任务状态（批量结束=2，批量关闭=3）
     *
     * @param ids    任务ID列表
     * @param status 目标状态 2-已结束 3-已关闭
     */
    void batchUpdateStatus(List<Long> ids, Integer status);

    /**
     * 批量审核任务（仅草稿可审核：1-审核通过 3-审核不通过/已关闭）
     *
     * @param ids    任务ID列表
     * @param status 目标状态 1-审核通过 3-审核不通过(已关闭)
     */
    void batchAudit(List<Long> ids, Integer status);

}