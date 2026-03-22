package cn.c2p.mes.module.mes.controller.admin.report.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class WipTaskVO {

    private Long taskId;
    private Integer seq;
    private String procedureName;
    private Integer status;
    private BigDecimal planQty;
    private BigDecimal goodQty;
    private BigDecimal defectQty;

}
