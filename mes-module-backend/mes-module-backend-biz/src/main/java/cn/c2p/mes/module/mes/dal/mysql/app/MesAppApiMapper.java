package cn.c2p.mes.module.mes.dal.mysql.app;

import cn.c2p.mes.module.mes.dal.dataobject.workorder.WorkOrderDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;

/**
 * 小程序端聚合查询（只读）
 */
@Mapper
public interface MesAppApiMapper {

    @Select("""
            SELECT COUNT(1) FROM mes_task t
            INNER JOIN mes_work_order o ON t.work_order_id = o.id AND o.deleted = 0
            WHERE t.deleted = 0
              AND o.status = 1
              AND t.status <> 2
              AND JSON_CONTAINS(COALESCE(t.assignee_ids, '[]'), JSON_ARRAY(#{userId}))
            """)
    Long countMyUnfinishedTasks(@Param("userId") Long userId);

    @Select("""
            SELECT COUNT(1) FROM mes_record
            WHERE deleted = 0
              AND user_id = #{userId}
              AND DATE(create_time) = CURDATE()
            """)
    Long countTodayRecordsForUser(@Param("userId") Long userId);

    @Select("""
            SELECT COALESCE(SUM(good_qty), 0) FROM mes_record
            WHERE deleted = 0
              AND user_id = #{userId}
              AND DATE(create_time) = CURDATE()
            """)
    BigDecimal sumTodayGoodQtyForUser(@Param("userId") Long userId);

    @Select("""
            SELECT COALESCE(SUM(wage_amount), 0) FROM mes_record
            WHERE deleted = 0
              AND user_id = #{userId}
              AND DATE(create_time) = CURDATE()
            """)
    BigDecimal sumTodayWageForUser(@Param("userId") Long userId);

    @Select("SELECT COUNT(1) FROM mes_record WHERE deleted = 0 AND status = 0")
    Long countPendingApproveRecords();

    @Select("""
            SELECT o.*
            FROM mes_work_order o
            WHERE o.deleted = 0
              AND o.status = 1
              AND EXISTS (
                SELECT 1 FROM mes_task t
                WHERE t.deleted = 0
                  AND t.work_order_id = o.id
                  AND JSON_CONTAINS(COALESCE(t.assignee_ids, '[]'), JSON_ARRAY(#{userId}))
              )
            ORDER BY o.id DESC
            LIMIT #{limit}
            """)
    List<WorkOrderDO> selectRecentProcessingWorkOrdersForUser(@Param("userId") Long userId, @Param("limit") int limit);
}
