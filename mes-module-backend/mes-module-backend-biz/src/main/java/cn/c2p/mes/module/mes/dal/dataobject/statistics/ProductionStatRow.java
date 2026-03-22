package cn.c2p.mes.module.mes.dal.dataobject.statistics;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductionStatRow {

    private String productCode;
    private String productName;
    private String period;
    private Long procedureId;
    private String procedureName;
    private BigDecimal totalGoodQty;

}
