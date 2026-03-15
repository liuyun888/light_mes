package cn.c2p.mes.module.mes.controller.admin.outbounditem.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 出库单明细分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class OutboundItemPageReqVO extends PageParam {

    @Schema(description = "出库单ID，关联 mes_outbound_order.id", example = "21902")
    private Long outboundOrderId;

    @Schema(description = "产品ID", example = "30706")
    private Long productId;

    @Schema(description = "产品名称（快照）", example = "liuyk")
    private String productName;

    @Schema(description = "产品编号（快照）")
    private String productCode;

    @Schema(description = "出库数量")
    private BigDecimal qty;

    @Schema(description = "计量单位ID（快照）", example = "32111")
    private Long unitId;

    @Schema(description = "计量单位名称（快照）", example = "liuyk")
    private String unitName;

    @Schema(description = "明细备注", example = "你猜")
    private String remark;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}