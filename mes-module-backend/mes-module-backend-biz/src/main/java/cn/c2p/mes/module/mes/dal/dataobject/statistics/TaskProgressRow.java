package cn.c2p.mes.module.mes.dal.dataobject.statistics;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 工序任务进展统计行（SQL 映射）
 */
@Data
public class TaskProgressRow {

    private String procedureName;
    private Long taskCount;
    private BigDecimal planQty;
    private BigDecimal goodQty;
    private BigDecimal defectQty;

}
