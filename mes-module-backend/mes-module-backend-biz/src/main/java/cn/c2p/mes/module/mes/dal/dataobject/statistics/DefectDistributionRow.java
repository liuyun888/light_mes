package cn.c2p.mes.module.mes.dal.dataobject.statistics;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DefectDistributionRow {

    private String period;
    private BigDecimal totalDefectQty;

}
