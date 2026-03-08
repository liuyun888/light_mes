package cn.c2p.mes.module.backend.dal.mysql.workorder;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.backend.controller.admin.whitelist.vo.UserDateCountVO;
import cn.c2p.mes.module.backend.dal.dataobject.workorder.WorkOrderDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import cn.c2p.mes.module.backend.controller.admin.workorder.vo.*;

/**
 * 轻MES-任务订单 Mapper
 *
 * @author QQ
 */
@Mapper
public interface WorkOrderMapper extends BaseMapperX<WorkOrderDO> {

    default PageResult<WorkOrderDO> selectPage(WorkOrderPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<WorkOrderDO>()
                .eqIfPresent(WorkOrderDO::getTaskId, reqVO.getTaskId())
                .eqIfPresent(WorkOrderDO::getUserId, reqVO.getUserId())
                .eqIfPresent(WorkOrderDO::getDeptId, reqVO.getDeptId())
                .eqIfPresent(WorkOrderDO::getStatus, reqVO.getStatus())
                .eqIfPresent(WorkOrderDO::getSubmitContent, reqVO.getSubmitContent())
                .eqIfPresent(WorkOrderDO::getAuditReason, reqVO.getAuditReason())
                .eqIfPresent(WorkOrderDO::getAmount, reqVO.getAmount())
                .betweenIfPresent(WorkOrderDO::getReceiveTime, reqVO.getReceiveTime())
                .betweenIfPresent(WorkOrderDO::getSubmitTime, reqVO.getSubmitTime())
                .betweenIfPresent(WorkOrderDO::getFinishTime, reqVO.getFinishTime())
                .betweenIfPresent(WorkOrderDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(WorkOrderDO::getId));
    }

    default long selectCountByTaskId(Long taskId) {
        return selectCount(WorkOrderDO::getTaskId, taskId);
    }

    default long selectCountByTaskIdAndUserId(Long taskId, Long userId) {
        return selectCount(new LambdaQueryWrapperX<WorkOrderDO>()
                .eq(WorkOrderDO::getTaskId, taskId)
                .eq(WorkOrderDO::getUserId, userId));
    }

    /**
     * 根据任务ID、用户ID查询一条工单（会员端已领取时查工单状态）
     */
    default WorkOrderDO selectOneByTaskIdAndUserId(Long taskId, Long userId) {
        return selectOne(new LambdaQueryWrapperX<WorkOrderDO>()
                .eq(WorkOrderDO::getTaskId, taskId)
                .eq(WorkOrderDO::getUserId, userId));
    }

    /**
     * 根据任务ID、用户ID、状态查询一条工单（用于会员端「去完成」）
     */
    default WorkOrderDO selectOneByTaskIdAndUserIdAndStatus(Long taskId, Long userId, Integer status) {
        return selectOne(new LambdaQueryWrapperX<WorkOrderDO>()
                .eq(WorkOrderDO::getTaskId, taskId)
                .eq(WorkOrderDO::getUserId, userId)
                .eq(WorkOrderDO::getStatus, status));
    }

    /**
     * 统计某任务下已认领的工单数（排除已取消 status=6）
     */
    default long selectCountByTaskIdExcludeCanceled(Long taskId) {
        return selectCount(new LambdaQueryWrapperX<WorkOrderDO>()
                .eq(WorkOrderDO::getTaskId, taskId)
                .ne(WorkOrderDO::getStatus, 6));
    }

    /**
     * 统计某任务下指定状态的工单数
     */
    default long selectCountByTaskIdAndStatus(Long taskId, Integer status) {
        return selectCount(new LambdaQueryWrapperX<WorkOrderDO>()
                .eq(WorkOrderDO::getTaskId, taskId)
                .eq(WorkOrderDO::getStatus, status));
    }

    /**
     * 按日期统计订单数量（用于首页折线图）
     */
    @Select("SELECT DATE(create_time) as date, COUNT(*) as count FROM backend_work_order WHERE create_time >= #{start} AND create_time < #{end} GROUP BY DATE(create_time) ORDER BY date")
    List<UserDateCountVO> selectOrderCountByDateRange(@Param("start") String start, @Param("end") String end);

    /**
     * 会员端-我的工单分页：按用户ID与状态筛选，已完成按完成时间倒序，待完成按ID倒序
     */
    default PageResult<WorkOrderDO> selectPageByUserIdAndStatus(PageParam pageParam, Long userId, List<Integer> statusList, boolean orderByFinishTimeDesc) {
        LambdaQueryWrapperX<WorkOrderDO> wrapper = new LambdaQueryWrapperX<WorkOrderDO>()
                .eq(WorkOrderDO::getUserId, userId)
                .in(WorkOrderDO::getStatus, statusList);
        if (orderByFinishTimeDesc) {
            wrapper.orderByDesc(WorkOrderDO::getFinishTime);
        } else {
            wrapper.orderByDesc(WorkOrderDO::getId);
        }
        return selectPage(pageParam, wrapper);
    }

}