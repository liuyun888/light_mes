package cn.c2p.mes.module.mes.controller.admin.report.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class DefectDistributionRespVO {

    private String period;
    private BigDecimal totalDefectQty;
    @Schema(description = "占区间内不良总量百分比")
    private BigDecimal percentage;

}
