package cn.c2p.mes.module.mes.controller.admin.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "绩效指标（今日）")
@Data
public class PerformanceMetricsVO {

    @Schema(description = "今日报工条数")
    private Long todayReportCount;
    @Schema(description = "今日良品数")
    private BigDecimal todayGoodQty;
    @Schema(description = "今日不良品数")
    private BigDecimal todayDefectQty;
    @Schema(description = "今日不良品率(%)，良品+不良为0时为0")
    private BigDecimal todayDefectRatePercent;
    @Schema(description = "执行中工单数")
    private Long processingWorkOrderCount;

}
