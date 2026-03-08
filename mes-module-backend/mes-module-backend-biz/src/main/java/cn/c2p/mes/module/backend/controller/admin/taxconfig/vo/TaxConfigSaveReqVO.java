package cn.c2p.mes.module.backend.controller.admin.taxconfig.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDate;
import java.util.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Schema(description = "管理后台 - 轻MES-个税配置新增/修改 Request VO")
@Data
public class TaxConfigSaveReqVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "13486")
    private Long id;

    @Schema(description = "区间下限(含)", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "区间下限(含)不能为空")
    private BigDecimal minAmount;

    @Schema(description = "区间上限(不含, NULL表示无穷大)")
    private BigDecimal maxAmount;

    @Schema(description = "税率(%)", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "税率(%)不能为空")
    private BigDecimal taxRate;

    @Schema(description = "速算扣除数", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "速算扣除数不能为空")
    private BigDecimal quickDeduction;

    @Schema(description = "可扣除费用(20%)")
    private BigDecimal deductibleExpense;

    @Schema(description = "累计减除费用（固定值5000，跨月则乘以月份数）")
    private BigDecimal cumulativeDeduction;

    @Schema(description = "生效日期")
    private LocalDate effectiveDate;

}