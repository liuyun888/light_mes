package cn.c2p.mes.module.mes.service.dashboard;

import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.module.mes.dal.dataobject.workorder.WorkOrderDO;

import java.time.LocalDateTime;

public final class WorkOrderProgressQueryHelper {

    private WorkOrderProgressQueryHelper() {
    }

    public static LambdaQueryWrapperX<WorkOrderDO> buildWrapper(String viewType, LocalDateTime now) {
        String vt = viewType == null ? "processing" : viewType;
        LambdaQueryWrapperX<WorkOrderDO> w = new LambdaQueryWrapperX<>();
        switch (vt) {
            case "not_start" -> w.eq(WorkOrderDO::getStatus, 0);
            case "processing" -> w.eq(WorkOrderDO::getStatus, 1);
            case "due_3days" -> w.in(WorkOrderDO::getStatus, 0, 1)
                    .ge(WorkOrderDO::getPlanEnd, now)
                    .le(WorkOrderDO::getPlanEnd, now.plusDays(3));
            case "overdue" -> w.in(WorkOrderDO::getStatus, 0, 1)
                    .lt(WorkOrderDO::getPlanEnd, now);
            case "overdue_done" -> w.eq(WorkOrderDO::getStatus, 2)
                    .isNotNull(WorkOrderDO::getActualEnd)
                    .isNotNull(WorkOrderDO::getPlanEnd)
                    .apply("actual_end > plan_end")
                    .apply("YEAR(actual_end) = YEAR(NOW()) AND MONTH(actual_end) = MONTH(NOW())");
            case "today_done" -> w.eq(WorkOrderDO::getStatus, 2)
                    .apply("DATE(actual_end) = CURDATE()");
            case "month_done" -> w.eq(WorkOrderDO::getStatus, 2)
                    // MySQL 无 YEAR_MONTH() 函数，需用 EXTRACT(YEAR_MONTH FROM …)
                    .apply("EXTRACT(YEAR_MONTH FROM actual_end) = EXTRACT(YEAR_MONTH FROM NOW())");
            default -> w.eq(WorkOrderDO::getStatus, 1);
        }
        w.orderByDesc(WorkOrderDO::getId);
        return w;
    }

}
