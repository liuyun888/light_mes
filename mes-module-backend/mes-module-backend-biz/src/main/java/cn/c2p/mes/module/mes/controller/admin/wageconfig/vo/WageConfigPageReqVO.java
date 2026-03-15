package cn.c2p.mes.module.mes.controller.admin.wageconfig.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 绩效工资配置（工价明细）分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WageConfigPageReqVO extends PageParam {

    @Schema(description = "产品ID（维度含product时必填）", example = "21730")
    private Long productId;

    @Schema(description = "工序ID（维度含procedure时必填）", example = "23486")
    private Long procedureId;

    @Schema(description = "用户ID（维度含user时必填）", example = "26155")
    private Long userId;

    @Schema(description = "计价方式：1计件 2计时", example = "1")
    private Integer pricingType;

    @Schema(description = "工资单价（元/件 或 元/小时）", example = "29128")
    private BigDecimal unitPrice;

    @Schema(description = "标准时产（个/小时），可为空")
    private BigDecimal stdQtyPerHour;

    @Schema(description = "标准工时（分钟/个），可为空")
    private BigDecimal stdMinutesPerItem;

    @Schema(description = "备注", example = "你猜")
    private String remark;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}