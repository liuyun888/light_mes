package cn.c2p.mes.module.mes.service.dashboard;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 看板时间范围（按服务器时区）
 */
public final class DashboardTimeUtils {

    private DashboardTimeUtils() {
    }

    public static LocalDateTime[] rangeForTaskProgress(String timeRange) {
        LocalDate today = LocalDate.now();
        return switch (timeRange == null ? "today" : timeRange) {
            case "yesterday" -> new LocalDateTime[]{
                    today.minusDays(1).atStartOfDay(),
                    today.minusDays(1).atTime(LocalTime.MAX)
            };
            case "month" -> new LocalDateTime[]{
                    today.withDayOfMonth(1).atStartOfDay(),
                    LocalDateTime.now()
            };
            default -> new LocalDateTime[]{
                    today.atStartOfDay(),
                    today.atTime(LocalTime.MAX)
            };
        };
    }

}
