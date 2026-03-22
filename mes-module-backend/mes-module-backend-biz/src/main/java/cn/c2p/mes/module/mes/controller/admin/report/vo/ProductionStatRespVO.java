package cn.c2p.mes.module.mes.controller.admin.report.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductionStatRespVO {

    private String productCode;
    private String productName;
    private String period;
    private Long procedureId;
    private String procedureName;
    private BigDecimal totalGoodQty;

}
