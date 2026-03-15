package cn.c2p.mes.module.mes.controller.admin.wageconfig.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Schema(description = "管理后台 - 绩效工资配置（工价明细）新增/修改 Request VO")
@Data
public class WageConfigSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "28877")
    private Long id;

    @Schema(description = "产品ID（维度含product时必填）", example = "21730")
    private Long productId;

    @Schema(description = "工序ID（维度含procedure时必填）", example = "23486")
    private Long procedureId;

    @Schema(description = "用户ID（维度含user时必填）", example = "26155")
    private Long userId;

    @Schema(description = "计价方式：1计件 2计时", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "计价方式：1计件 2计时不能为空")
    private Integer pricingType;

    @Schema(description = "工资单价（元/件 或 元/小时）", requiredMode = Schema.RequiredMode.REQUIRED, example = "29128")
    @NotNull(message = "工资单价（元/件 或 元/小时）不能为空")
    private BigDecimal unitPrice;

    @Schema(description = "标准时产（个/小时），可为空")
    private BigDecimal stdQtyPerHour;

    @Schema(description = "标准工时（分钟/个），可为空")
    private BigDecimal stdMinutesPerItem;

    @Schema(description = "备注", example = "你猜")
    private String remark;

}