package cn.c2p.mes.module.mes.controller.admin.outboundorder.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 出库单 Response VO")
@Data
@ExcelIgnoreUnannotated
public class OutboundOrderRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "21619")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "出库单编号（租户内唯一）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("出库单编号（租户内唯一）")
    private String outboundNo;

    @Schema(description = "出库类型：1生产领料 2销售出库 3其他出库", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("出库类型：1生产领料 2销售出库 3其他出库")
    private Integer outboundType;

    @Schema(description = "关联工单ID（生产领料时填写）", example = "29438")
    @ExcelProperty("关联工单ID（生产领料时填写）")
    private Long workOrderId;

    @Schema(description = "关联工单编号（冗余快照）")
    @ExcelProperty("关联工单编号（冗余快照）")
    private String workOrderNo;

    @Schema(description = "状态：0待审核 1已审核 2已驳回", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("状态：0待审核 1已审核 2已驳回")
    private Integer status;

    @Schema(description = "出库总数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("出库总数量")
    private BigDecimal totalQty;

    @Schema(description = "审核人用户ID", example = "14230")
    @ExcelProperty("审核人用户ID")
    private Long approveUserId;

    @Schema(description = "审核时间")
    @ExcelProperty("审核时间")
    private LocalDateTime approveTime;

    @Schema(description = "审核备注", example = "你说的对")
    @ExcelProperty("审核备注")
    private String approveRemark;

    @Schema(description = "出库备注", example = "随便")
    @ExcelProperty("出库备注")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}