package cn.c2p.mes.module.mes.controller.app.stock.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "用户 App - 产品库存摘要")
@Data
public class AppStockProductRespVO {

    @Schema(description = "产品ID")
    private Long id;

    @Schema(description = "产品编号")
    private String code;

    @Schema(description = "产品名称")
    private String name;

    @Schema(description = "规格型号")
    private String spec;

    @Schema(description = "当前库存")
    private BigDecimal stockQty;

    @Schema(description = "单位ID")
    private Long unitId;

    @Schema(description = "库存预警值")
    private BigDecimal stockWarnQty;

}
