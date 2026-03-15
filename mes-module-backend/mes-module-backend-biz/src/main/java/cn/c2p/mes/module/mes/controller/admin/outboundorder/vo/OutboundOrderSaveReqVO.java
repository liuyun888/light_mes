package cn.c2p.mes.module.mes.controller.admin.outboundorder.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 出库单新增/修改 Request VO")
@Data
public class OutboundOrderSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "21619")
    private Long id;

    @Schema(description = "出库单编号（租户内唯一）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "出库单编号（租户内唯一）不能为空")
    private String outboundNo;

    @Schema(description = "出库类型：1生产领料 2销售出库 3其他出库", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "出库类型：1生产领料 2销售出库 3其他出库不能为空")
    private Integer outboundType;

    @Schema(description = "关联工单ID（生产领料时填写）", example = "29438")
    private Long workOrderId;

    @Schema(description = "关联工单编号（冗余快照）")
    private String workOrderNo;

    @Schema(description = "状态：0待审核 1已审核 2已驳回", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "状态：0待审核 1已审核 2已驳回不能为空")
    private Integer status;

    @Schema(description = "出库总数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "出库总数量不能为空")
    private BigDecimal totalQty;

    @Schema(description = "审核人用户ID", example = "14230")
    private Long approveUserId;

    @Schema(description = "审核时间")
    private LocalDateTime approveTime;

    @Schema(description = "审核备注", example = "你说的对")
    private String approveRemark;

    @Schema(description = "出库备注", example = "随便")
    private String remark;

}