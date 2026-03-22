package cn.c2p.mes.module.mes.controller.admin.report.vo;

import cn.c2p.mes.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Data
@EqualsAndHashCode(callSuper = true)
public class ProductionStatReqVO extends PageParam {

    @Schema(description = "报工创建时间范围", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "时间范围不能为空")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    @Schema(description = "by_product / by_procedure_product")
    private String bizDimension = "by_product";

    @Schema(description = "day / week / month")
    private String timeGranularity = "day";

    private Long productId;
    private String productName;
    private Long userId;
    private Long procedureId;

}
