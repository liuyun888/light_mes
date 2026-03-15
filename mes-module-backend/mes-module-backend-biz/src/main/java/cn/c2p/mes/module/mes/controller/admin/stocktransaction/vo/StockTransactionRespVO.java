package cn.c2p.mes.module.mes.controller.admin.stocktransaction.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 库存收发明细流水 Response VO")
@Data
@ExcelIgnoreUnannotated
public class StockTransactionRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1315")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "产品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "5210")
    @ExcelProperty("产品ID")
    private Long productId;

    @Schema(description = "产品名称（快照）", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @ExcelProperty("产品名称（快照）")
    private String productName;

    @Schema(description = "产品编号（快照）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("产品编号（快照）")
    private String productCode;

    @Schema(description = "业务类型：1入库 2出库", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("业务类型：1入库 2出库")
    private Integer bizType;

    @Schema(description = "关联业务单据ID（入库单/出库单ID）", requiredMode = Schema.RequiredMode.REQUIRED, example = "24320")
    @ExcelProperty("关联业务单据ID（入库单/出库单ID）")
    private Long bizId;

    @Schema(description = "关联业务单据编号（快照）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("关联业务单据编号（快照）")
    private String bizNo;

    @Schema(description = "变动数量（正数入库，负数出库）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("变动数量（正数入库，负数出库）")
    private BigDecimal qty;

    @Schema(description = "变动前库存数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("变动前库存数量")
    private BigDecimal beforeQty;

    @Schema(description = "变动后库存数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("变动后库存数量")
    private BigDecimal afterQty;

    @Schema(description = "备注", example = "你猜")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}