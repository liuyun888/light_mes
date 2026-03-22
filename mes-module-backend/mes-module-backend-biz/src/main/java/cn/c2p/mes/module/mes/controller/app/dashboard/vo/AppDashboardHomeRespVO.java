package cn.c2p.mes.module.mes.controller.app.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "用户 App - 工作台首页")
@Data
public class AppDashboardHomeRespVO {

    @Schema(description = "我的未完成任务数")
    private Long myTaskCount;

    @Schema(description = "今日我的良品数")
    private BigDecimal todayGoodQty;

    @Schema(description = "今日我的报工次数")
    private Long todayRecordCount;

    @Schema(description = "待审批报工数（有审批权限时返回）")
    private Long pendingApproveCount;

    @Schema(description = "今日我的预计工资汇总")
    private BigDecimal todayWage;

    @Schema(description = "最近执行中工单（与我相关）")
    private List<AppRecentWorkOrderVO> recentOrders;
}
