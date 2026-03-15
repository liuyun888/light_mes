package cn.c2p.mes.module.mes.controller.admin.stocktransaction.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Schema(description = "管理后台 - 库存收发明细流水新增/修改 Request VO")
@Data
public class StockTransactionSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1315")
    private Long id;

    @Schema(description = "产品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "5210")
    @NotNull(message = "产品ID不能为空")
    private Long productId;

    @Schema(description = "产品名称（快照）", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotEmpty(message = "产品名称（快照）不能为空")
    private String productName;

    @Schema(description = "产品编号（快照）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "产品编号（快照）不能为空")
    private String productCode;

    @Schema(description = "业务类型：1入库 2出库", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "业务类型：1入库 2出库不能为空")
    private Integer bizType;

    @Schema(description = "关联业务单据ID（入库单/出库单ID）", requiredMode = Schema.RequiredMode.REQUIRED, example = "24320")
    @NotNull(message = "关联业务单据ID（入库单/出库单ID）不能为空")
    private Long bizId;

    @Schema(description = "关联业务单据编号（快照）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "关联业务单据编号（快照）不能为空")
    private String bizNo;

    @Schema(description = "变动数量（正数入库，负数出库）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "变动数量（正数入库，负数出库）不能为空")
    private BigDecimal qty;

    @Schema(description = "变动前库存数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "变动前库存数量不能为空")
    private BigDecimal beforeQty;

    @Schema(description = "变动后库存数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "变动后库存数量不能为空")
    private BigDecimal afterQty;

    @Schema(description = "备注", example = "你猜")
    private String remark;

}