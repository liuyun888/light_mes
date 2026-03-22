package cn.c2p.mes.module.mes.dal.dataobject.statistics;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class WageReportRow {

    private Long userId;
    private String userName;
    private BigDecimal totalGoodQty;
    private BigDecimal totalWorkHours;
    private Long reportCount;
    private BigDecimal totalWage;

}
