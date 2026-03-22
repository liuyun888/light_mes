package cn.c2p.mes.module.mes.controller.admin.report.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class WageReportRespVO {

    private Long userId;
    private String userName;
    private BigDecimal totalGoodQty;
    private BigDecimal totalWorkHours;
    private Long reportCount;
    private BigDecimal totalWage;

}
