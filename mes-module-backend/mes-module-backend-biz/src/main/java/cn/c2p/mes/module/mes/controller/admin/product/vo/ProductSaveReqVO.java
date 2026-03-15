package cn.c2p.mes.module.mes.controller.admin.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Schema(description = "管理后台 - 产品定义新增/修改 Request VO")
@Data
public class ProductSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "11686")
    private Long id;

    @Schema(description = "产品编号（创建后不可修改）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "产品编号（创建后不可修改）不能为空")
    private String code;

    @Schema(description = "产品名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "李四")
    @NotEmpty(message = "产品名称不能为空")
    private String name;

    @Schema(description = "规格型号")
    private String spec;

    @Schema(description = "计量单位ID，关联 mes_unit.id", example = "16731")
    private Long unitId;

    @Schema(description = "默认工艺路线ID，关联 mes_route.id", example = "3664")
    private Long defaultRouteId;

    @Schema(description = "当前库存数量（由入库/出库自动维护）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "当前库存数量（由入库/出库自动维护）不能为空")
    private BigDecimal stockQty;

    @Schema(description = "库存预警数量，低于该值时报警")
    private BigDecimal stockWarnQty;

    @Schema(description = "自定义字段 JSON Map<String,Object>")
    private String customFields;

    @Schema(description = "备注", example = "随便")
    private String remark;

}