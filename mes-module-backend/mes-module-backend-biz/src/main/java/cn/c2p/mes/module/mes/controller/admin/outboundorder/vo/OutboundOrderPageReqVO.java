package cn.c2p.mes.module.mes.controller.admin.outboundorder.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 出库单分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class OutboundOrderPageReqVO extends PageParam {

    @Schema(description = "出库单编号（租户内唯一）")
    private String outboundNo;

    @Schema(description = "出库类型：1生产领料 2销售出库 3其他出库", example = "2")
    private Integer outboundType;

    @Schema(description = "关联工单ID（生产领料时填写）", example = "29438")
    private Long workOrderId;

    @Schema(description = "关联工单编号（冗余快照）")
    private String workOrderNo;

    @Schema(description = "状态：0待审核 1已审核 2已驳回", example = "2")
    private Integer status;

    @Schema(description = "出库总数量")
    private BigDecimal totalQty;

    @Schema(description = "审核人用户ID", example = "14230")
    private Long approveUserId;

    @Schema(description = "审核时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] approveTime;

    @Schema(description = "审核备注", example = "你说的对")
    private String approveRemark;

    @Schema(description = "出库备注", example = "随便")
    private String remark;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}