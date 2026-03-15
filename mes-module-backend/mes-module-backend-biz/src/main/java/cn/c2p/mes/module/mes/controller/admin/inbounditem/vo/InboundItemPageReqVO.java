package cn.c2p.mes.module.mes.controller.admin.inbounditem.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 入库单明细分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class InboundItemPageReqVO extends PageParam {

    @Schema(description = "入库单ID，关联 mes_inbound_order.id", example = "583")
    private Long inboundOrderId;

    @Schema(description = "产品ID", example = "4651")
    private Long productId;

    @Schema(description = "产品名称（快照）", example = "liuyk")
    private String productName;

    @Schema(description = "产品编号（快照）")
    private String productCode;

    @Schema(description = "入库数量")
    private BigDecimal qty;

    @Schema(description = "计量单位ID（快照）", example = "27984")
    private Long unitId;

    @Schema(description = "计量单位名称（快照）", example = "王五")
    private String unitName;

    @Schema(description = "明细备注", example = "随便")
    private String remark;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}