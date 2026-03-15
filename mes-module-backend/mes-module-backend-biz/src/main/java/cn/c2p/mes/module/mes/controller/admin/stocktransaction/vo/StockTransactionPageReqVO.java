package cn.c2p.mes.module.mes.controller.admin.stocktransaction.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 库存收发明细流水分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class StockTransactionPageReqVO extends PageParam {

    @Schema(description = "产品ID", example = "5210")
    private Long productId;

    @Schema(description = "产品名称（快照）", example = "张三")
    private String productName;

    @Schema(description = "产品编号（快照）")
    private String productCode;

    @Schema(description = "业务类型：1入库 2出库", example = "2")
    private Integer bizType;

    @Schema(description = "关联业务单据ID（入库单/出库单ID）", example = "24320")
    private Long bizId;

    @Schema(description = "关联业务单据编号（快照）")
    private String bizNo;

    @Schema(description = "变动数量（正数入库，负数出库）")
    private BigDecimal qty;

    @Schema(description = "变动前库存数量")
    private BigDecimal beforeQty;

    @Schema(description = "变动后库存数量")
    private BigDecimal afterQty;

    @Schema(description = "备注", example = "你猜")
    private String remark;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}