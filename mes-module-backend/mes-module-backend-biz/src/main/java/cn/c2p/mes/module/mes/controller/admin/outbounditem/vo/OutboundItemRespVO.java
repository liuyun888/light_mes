package cn.c2p.mes.module.mes.controller.admin.outbounditem.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 出库单明细 Response VO")
@Data
@ExcelIgnoreUnannotated
public class OutboundItemRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "31508")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "出库单ID，关联 mes_outbound_order.id", requiredMode = Schema.RequiredMode.REQUIRED, example = "21902")
    @ExcelProperty("出库单ID，关联 mes_outbound_order.id")
    private Long outboundOrderId;

    @Schema(description = "产品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "30706")
    @ExcelProperty("产品ID")
    private Long productId;

    @Schema(description = "产品名称（快照）", requiredMode = Schema.RequiredMode.REQUIRED, example = "liuyk")
    @ExcelProperty("产品名称（快照）")
    private String productName;

    @Schema(description = "产品编号（快照）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("产品编号（快照）")
    private String productCode;

    @Schema(description = "出库数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("出库数量")
    private BigDecimal qty;

    @Schema(description = "计量单位ID（快照）", example = "32111")
    @ExcelProperty("计量单位ID（快照）")
    private Long unitId;

    @Schema(description = "计量单位名称（快照）", example = "liuyk")
    @ExcelProperty("计量单位名称（快照）")
    private String unitName;

    @Schema(description = "明细备注", example = "你猜")
    @ExcelProperty("明细备注")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}