package cn.c2p.mes.module.mes.dal.dataobject.statistics;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class EmployeePerformanceRow {

    private Long userId;
    private String userName;
    private String procedureName;
    private BigDecimal totalGoodQty;
    private BigDecimal totalDefectQty;
    private Long reportCount;
    /** 良品率 % */
    private BigDecimal passRatePercent;
    private BigDecimal totalWorkHours;
    private BigDecimal actualQtyPerHour;

}
