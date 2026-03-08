package cn.c2p.mes.module.backend.controller.admin.taxconfig.vo;

import lombok.*;

import java.time.LocalDate;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 轻MES-个税配置分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class TaxConfigPageReqVO extends PageParam {

    @Schema(description = "区间下限(含)")
    private BigDecimal minAmount;

    @Schema(description = "区间上限(不含, NULL表示无穷大)")
    private BigDecimal maxAmount;

    @Schema(description = "税率(%)")
    private BigDecimal taxRate;

    @Schema(description = "速算扣除数")
    private BigDecimal quickDeduction;

    @Schema(description = "生效日期")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDate[] effectiveDate;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}