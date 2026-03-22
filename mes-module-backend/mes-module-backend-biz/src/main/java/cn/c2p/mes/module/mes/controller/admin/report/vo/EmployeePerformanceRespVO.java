package cn.c2p.mes.module.mes.controller.admin.report.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class EmployeePerformanceRespVO {

    private Long userId;
    private String userName;
    private String procedureName;
    private BigDecimal totalGoodQty;
    private BigDecimal totalDefectQty;
    private Long reportCount;
    private BigDecimal passRatePercent;
    private BigDecimal totalWorkHours;
    private BigDecimal actualQtyPerHour;

}
