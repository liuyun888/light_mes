package cn.c2p.mes.module.mes.dal.mysql.task;

import java.math.BigDecimal;
import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.task.TaskDO;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.mes.controller.admin.task.vo.*;

/**
 * 工序任务（工单下每道工序对应一条记录） Mapper
 *
 * @author QQ
 */
@Mapper
public interface TaskMapper extends BaseMapperX<TaskDO> {

    @Select("SELECT COUNT(1) FROM mes_task WHERE work_order_id = #{workOrderId} AND deleted = 0")
    Integer countByWorkOrderId(@Param("workOrderId") Long workOrderId);

    default List<TaskDO> selectListByWorkOrderId(Long workOrderId) {
        return selectList(new LambdaQueryWrapperX<TaskDO>()
                .eq(TaskDO::getWorkOrderId, workOrderId)
                .orderByAsc(TaskDO::getSeq));
    }

    /**
     * 小程序：当前用户被指派的任务，且工单执行中
     */
    default List<TaskDO> selectMyTasks(Long userId, Integer taskStatus) {
        LambdaQueryWrapper<TaskDO> w = new LambdaQueryWrapper<TaskDO>()
                .apply("JSON_CONTAINS(COALESCE(assignee_ids, '[]'), JSON_ARRAY({0}))", userId)
                .apply("EXISTS (SELECT 1 FROM mes_work_order o WHERE o.id = mes_task.work_order_id AND o.deleted = 0 AND o.status = 1)")
                .eq(taskStatus != null, TaskDO::getStatus, taskStatus)
                .orderByDesc(TaskDO::getWorkOrderId)
                .orderByAsc(TaskDO::getSeq);
        return selectList(w);
    }

    /**
     * 小程序：我的任务分页（执行中工单）
     */
    default PageResult<TaskDO> selectMyTaskPage(Long userId, Integer taskStatus, String procedureName, PageParam pageParam) {
        LambdaQueryWrapper<TaskDO> w = new LambdaQueryWrapper<TaskDO>()
                .apply("JSON_CONTAINS(COALESCE(assignee_ids, '[]'), JSON_ARRAY({0}))", userId)
                .apply("EXISTS (SELECT 1 FROM mes_work_order o WHERE o.id = mes_task.work_order_id AND o.deleted = 0 AND o.status = 1)")
                .eq(taskStatus != null, TaskDO::getStatus, taskStatus)
                .like(StrUtil.isNotBlank(procedureName), TaskDO::getProcedureName, procedureName)
                .orderByDesc(TaskDO::getWorkOrderId)
                .orderByAsc(TaskDO::getSeq);
        return selectPage(pageParam, w);
    }

    @Update("""
            UPDATE mes_task
            SET status = 1
            WHERE work_order_id = #{workOrderId}
              AND seq = 1
              AND deleted = 0
            """)
    void updateStatusForFirstSeq(@Param("workOrderId") Long workOrderId);

    @Update("""
            UPDATE mes_task
            SET status = 0
            WHERE work_order_id = #{workOrderId}
              AND deleted = 0
            """)
    void resetStatusByWorkOrderId(@Param("workOrderId") Long workOrderId);

    @Update("""
            UPDATE mes_task
            SET status = 2
            WHERE work_order_id = #{workOrderId}
              AND status != 2
              AND deleted = 0
            """)
    void finishAllByWorkOrderId(@Param("workOrderId") Long workOrderId);

    @Update("""
            UPDATE mes_task
            SET good_qty = IFNULL(good_qty, 0) + #{deltaGood},
                defect_qty = IFNULL(defect_qty, 0) + #{deltaDefect}
            WHERE id = #{taskId} AND deleted = 0
            """)
    void incrementGoodDefectQty(@Param("taskId") Long taskId,
                                @Param("deltaGood") BigDecimal deltaGood,
                                @Param("deltaDefect") BigDecimal deltaDefect);

    default TaskDO selectByWorkOrderIdAndSeq(Long workOrderId, Integer seq) {
        return selectOne(new LambdaQueryWrapperX<TaskDO>()
                .eq(TaskDO::getWorkOrderId, workOrderId)
                .eq(TaskDO::getSeq, seq));
    }

    default TaskDO selectByWorkOrderIdAndProcedureName(Long workOrderId, String procedureName) {
        return selectOne(new LambdaQueryWrapperX<TaskDO>()
                .eq(TaskDO::getWorkOrderId, workOrderId)
                .eq(TaskDO::getProcedureName, procedureName)
                .last("LIMIT 1"));
    }

    default PageResult<TaskDO> selectPage(TaskPageReqVO reqVO) {
        LambdaQueryWrapper<TaskDO> w = new LambdaQueryWrapperX<TaskDO>()
                .eqIfPresent(TaskDO::getWorkOrderId, reqVO.getWorkOrderId())
                .eqIfPresent(TaskDO::getProcedureId, reqVO.getProcedureId())
                .likeIfPresent(TaskDO::getProcedureName, reqVO.getProcedureName())
                .eqIfPresent(TaskDO::getSeq, reqVO.getSeq())
                .eqIfPresent(TaskDO::getStatus, reqVO.getStatus())
                .eqIfPresent(TaskDO::getPricingType, reqVO.getPricingType())
                .eqIfPresent(TaskDO::getPlanQty, reqVO.getPlanQty())
                .eqIfPresent(TaskDO::getGoodQty, reqVO.getGoodQty())
                .eqIfPresent(TaskDO::getDefectQty, reqVO.getDefectQty())
                .eqIfPresent(TaskDO::getReportRatio, reqVO.getReportRatio())
                .eqIfPresent(TaskDO::getAssigneeIds, reqVO.getAssigneeIds())
                .eqIfPresent(TaskDO::getPlanStart, reqVO.getPlanStart())
                .eqIfPresent(TaskDO::getPlanEnd, reqVO.getPlanEnd())
                .betweenIfPresent(TaskDO::getCreateTime, reqVO.getCreateTime());

        if (StrUtil.isNotBlank(reqVO.getWorkOrderNo())) {
            w = w.apply("EXISTS (SELECT 1 FROM mes_work_order o WHERE o.id = mes_task.work_order_id AND o.deleted = 0 AND o.order_no LIKE CONCAT('%',{0},'%'))",
                    reqVO.getWorkOrderNo());
        }
        if (StrUtil.isNotBlank(reqVO.getProductName())) {
            w = w.apply("EXISTS (SELECT 1 FROM mes_work_order o WHERE o.id = mes_task.work_order_id AND o.deleted = 0 AND o.product_name LIKE CONCAT('%',{0},'%'))",
                    reqVO.getProductName());
        }
        if (StrUtil.isNotBlank(reqVO.getProductSpec())) {
            w = w.apply("EXISTS (SELECT 1 FROM mes_work_order o INNER JOIN mes_product p ON p.id = o.product_id AND p.deleted = 0 WHERE o.id = mes_task.work_order_id AND o.deleted = 0 AND p.spec LIKE CONCAT('%',{0},'%'))",
                    reqVO.getProductSpec());
        }
        if (reqVO.getAssigneeId() != null) {
            w = w.apply("JSON_CONTAINS(COALESCE(assignee_ids, '[]'), JSON_ARRAY({0}))", reqVO.getAssigneeId());
        }

        applyTaskPageOrder(w, reqVO);
        return selectPage(reqVO, w);
    }

    private static void applyTaskPageOrder(LambdaQueryWrapper<TaskDO> w, TaskPageReqVO reqVO) {
        String field = reqVO.getOrderField();
        boolean asc = "asc".equalsIgnoreCase(StrUtil.nullToDefault(reqVO.getOrderType(), "desc"));
        if (StrUtil.isBlank(field)) {
            w.orderByDesc(TaskDO::getWorkOrderId).orderByAsc(TaskDO::getSeq);
            return;
        }
        switch (field) {
            case "workOrderId" -> {
                if (asc) {
                    w.orderByAsc(TaskDO::getWorkOrderId);
                } else {
                    w.orderByDesc(TaskDO::getWorkOrderId);
                }
                w.orderByAsc(TaskDO::getSeq);
            }
            case "seq" -> {
                if (asc) {
                    w.orderByAsc(TaskDO::getSeq);
                } else {
                    w.orderByDesc(TaskDO::getSeq);
                }
            }
            case "status" -> {
                if (asc) {
                    w.orderByAsc(TaskDO::getStatus);
                } else {
                    w.orderByDesc(TaskDO::getStatus);
                }
            }
            case "planStart" -> {
                if (asc) {
                    w.orderByAsc(TaskDO::getPlanStart);
                } else {
                    w.orderByDesc(TaskDO::getPlanStart);
                }
            }
            case "createTime" -> {
                if (asc) {
                    w.orderByAsc(TaskDO::getCreateTime);
                } else {
                    w.orderByDesc(TaskDO::getCreateTime);
                }
            }
            case "id" -> {
                if (asc) {
                    w.orderByAsc(TaskDO::getId);
                } else {
                    w.orderByDesc(TaskDO::getId);
                }
            }
            default -> w.orderByDesc(TaskDO::getWorkOrderId).orderByAsc(TaskDO::getSeq);
        }
    }

}
