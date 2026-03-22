package cn.c2p.mes.module.mes.controller.admin.inboundorder.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 入库单新增/修改 Request VO")
@Data
public class InboundOrderSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "17214")
    private Long id;

    @Schema(description = "入库单编号（租户内唯一）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "入库单编号（租户内唯一）不能为空")
    private String inboundNo;

    @Schema(description = "入库类型：1生产入库 2采购入库 3其他入库", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "入库类型：1生产入库 2采购入库 3其他入库不能为空")
    private Integer inboundType;

    @Schema(description = "关联工单ID（生产入库时填写）", example = "2693")
    private Long workOrderId;

    @Schema(description = "关联工单编号（冗余快照）")
    private String workOrderNo;

    @Schema(description = "状态：0待审核 1已审核 2已驳回（保存时由服务端维护，可不传）", example = "0")
    private Integer status;

    @Schema(description = "入库总数量（可不传，由明细汇总）")
    private BigDecimal totalQty;

    @Schema(description = "审核人用户ID", example = "8659")
    private Long approveUserId;

    @Schema(description = "审核时间")
    private LocalDateTime approveTime;

    @Schema(description = "审核备注", example = "你说的对")
    private String approveRemark;

    @Schema(description = "入库备注", example = "你猜")
    private String remark;

    @Schema(description = "明细行（至少一行）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "请至少添加一行明细")
    @Valid
    private List<InboundItemLineReqVO> items;

    @Schema(description = "入库单明细行")
    @Data
    public static class InboundItemLineReqVO {

        @Schema(description = "产品ID", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "产品不能为空")
        private Long productId;

        @Schema(description = "入库数量", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "数量不能为空")
        private BigDecimal qty;

        @Schema(description = "明细备注")
        private String remark;
    }

}