package cn.c2p.mes.module.mes.controller.admin.inbounditem.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Schema(description = "管理后台 - 入库单明细新增/修改 Request VO")
@Data
public class InboundItemSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "3013")
    private Long id;

    @Schema(description = "入库单ID，关联 mes_inbound_order.id", requiredMode = Schema.RequiredMode.REQUIRED, example = "583")
    @NotNull(message = "入库单ID，关联 mes_inbound_order.id不能为空")
    private Long inboundOrderId;

    @Schema(description = "产品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "4651")
    @NotNull(message = "产品ID不能为空")
    private Long productId;

    @Schema(description = "产品名称（快照）", requiredMode = Schema.RequiredMode.REQUIRED, example = "liuyk")
    @NotEmpty(message = "产品名称（快照）不能为空")
    private String productName;

    @Schema(description = "产品编号（快照）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "产品编号（快照）不能为空")
    private String productCode;

    @Schema(description = "入库数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "入库数量不能为空")
    private BigDecimal qty;

    @Schema(description = "计量单位ID（快照）", example = "27984")
    private Long unitId;

    @Schema(description = "计量单位名称（快照）", example = "王五")
    private String unitName;

    @Schema(description = "明细备注", example = "随便")
    private String remark;

}