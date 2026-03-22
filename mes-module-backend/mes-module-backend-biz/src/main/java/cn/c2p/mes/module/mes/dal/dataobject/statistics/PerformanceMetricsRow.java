package cn.c2p.mes.module.mes.dal.dataobject.statistics;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 绩效指标单行汇总（今日维度）
 */
@Data
public class PerformanceMetricsRow {

    private Long todayReportCount;
    private BigDecimal todayGoodQty;
    private BigDecimal todayDefectQty;
    private Long processingWorkOrderCount;

}
