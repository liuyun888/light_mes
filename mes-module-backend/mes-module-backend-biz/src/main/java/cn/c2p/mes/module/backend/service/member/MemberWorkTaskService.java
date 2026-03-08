package cn.c2p.mes.module.backend.service.member;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.module.backend.controller.admin.member.vo.worktask.MemberWorkOrderPageReqVO;
import cn.c2p.mes.module.backend.controller.admin.member.vo.worktask.MemberWorkOrderRespVO;
import cn.c2p.mes.module.backend.controller.admin.member.vo.worktask.MemberWorkTaskPageReqVO;
import cn.c2p.mes.module.backend.controller.admin.member.vo.worktask.MemberWorkTaskRespVO;

/**
 * 会员端任务大厅 Service 接口
 */
public interface MemberWorkTaskService {

    /**
     * 任务大厅分页查询（带签约状态、是否已领取）
     *
     * @param userId 用户ID
     * @param reqVO  分页条件
     * @return 任务列表（含isSigned、received）
     */
    PageResult<MemberWorkTaskRespVO> getTaskPage(Long userId, MemberWorkTaskPageReqVO reqVO);

    /**
     * 获取单条任务详情（会员端，含签约状态、是否已领取）
     */
    MemberWorkTaskRespVO getTask(Long userId, Long taskId);

    /**
     * 认领任务
     *
     * @param userId 用户ID
     * @param taskId 任务ID
     * @return 订单ID
     */
    Long receiveTask(Long userId, Long taskId);

    /**
     * 去完成（将工单状态从待执行(1)改为待审核(2)，PC 端可确认完成/未完成）
     *
     * @param userId 用户ID
     * @param taskId 任务ID
     */
    void submitTask(Long userId, Long taskId);

    /**
     * 我的工单分页（待完成任务：状态1+2；已完成任务：状态4，按完成时间倒序，含税后佣金）
     *
     * @param userId 用户ID
     * @param reqVO  status=pending|completed，分页参数
     * @return 工单列表（含任务标题、税后佣金等）
     */
    PageResult<MemberWorkOrderRespVO> getMyWorkOrderPage(Long userId, MemberWorkOrderPageReqVO reqVO);
}
