package cn.c2p.mes.module.mes.dal.mysql.dashboard;

import cn.c2p.mes.module.mes.dal.dataobject.statistics.PerformanceMetricsRow;
import cn.c2p.mes.module.mes.dal.dataobject.statistics.RealtimeBroadcastRow;
import cn.c2p.mes.module.mes.dal.dataobject.statistics.TaskProgressRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 统计看板只读 SQL
 */
@Mapper
public interface DashboardMapper {

    @Select("""
            SELECT
              t.procedure_name AS procedureName,
              COUNT(DISTINCT t.id) AS taskCount,
              COALESCE(SUM(t.plan_qty), 0) AS planQty,
              COALESCE(SUM(r.good_qty_sum), 0) AS goodQty,
              COALESCE(SUM(r.defect_qty_sum), 0) AS defectQty
            FROM mes_task t
            LEFT JOIN (
              SELECT task_id,
                     SUM(good_qty) AS good_qty_sum,
                     SUM(defect_qty) AS defect_qty_sum
              FROM mes_record
              WHERE deleted = 0
                AND create_time >= #{start}
                AND create_time <= #{end}
              GROUP BY task_id
            ) r ON r.task_id = t.id
            WHERE t.deleted = 0
              AND (#{includeNotStart} = 1 OR t.status = 1)
            GROUP BY t.procedure_name
            ORDER BY t.procedure_name
            """)
    List<TaskProgressRow> selectTaskProgress(@Param("start") LocalDateTime start,
                                             @Param("end") LocalDateTime end,
                                             @Param("includeNotStart") int includeNotStart);

    @Select("""
            SELECT
              r.user_name AS userName,
              r.procedure_name AS procedureName,
              r.good_qty AS goodQty,
              r.defect_qty AS defectQty,
              r.create_time AS createTime,
              o.order_no AS orderNo,
              o.product_name AS productName
            FROM mes_record r
            INNER JOIN mes_work_order o ON r.work_order_id = o.id AND o.deleted = 0
            WHERE r.deleted = 0
            ORDER BY r.create_time DESC
            LIMIT #{limit}
            """)
    List<RealtimeBroadcastRow> selectRealtimeBroadcast(@Param("limit") int limit);

    @Select("""
            SELECT
              (SELECT COUNT(1) FROM mes_record WHERE deleted = 0 AND DATE(create_time) = CURDATE()) AS todayReportCount,
              (SELECT COALESCE(SUM(good_qty), 0) FROM mes_record WHERE deleted = 0 AND DATE(create_time) = CURDATE()) AS todayGoodQty,
              (SELECT COALESCE(SUM(defect_qty), 0) FROM mes_record WHERE deleted = 0 AND DATE(create_time) = CURDATE()) AS todayDefectQty,
              (SELECT COUNT(1) FROM mes_work_order WHERE deleted = 0 AND status = 1) AS processingWorkOrderCount
            """)
    PerformanceMetricsRow selectPerformanceMetricsToday();

}
