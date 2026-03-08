package cn.c2p.mes.module.backend.controller.admin.taxconfig.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDate;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 轻MES-个税配置 Response VO")
@Data
@ExcelIgnoreUnannotated
public class TaxConfigRespVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "13486")
    @ExcelProperty("主键")
    private Long id;

    @Schema(description = "区间下限(含)", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("区间下限(含)")
    private BigDecimal minAmount;

    @Schema(description = "区间上限(不含, NULL表示无穷大)")
    @ExcelProperty("区间上限(不含, NULL表示无穷大)")
    private BigDecimal maxAmount;

    @Schema(description = "税率(%)", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("税率(%)")
    private BigDecimal taxRate;

    @Schema(description = "速算扣除数", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("速算扣除数")
    private BigDecimal quickDeduction;

    @Schema(description = "可扣除费用(20%)")
    @ExcelProperty("可扣除费用(20%)")
    private BigDecimal deductibleExpense;

    @Schema(description = "累计减除费用（固定值5000，跨月则乘以月份数）")
    @ExcelProperty("累计减除费用")
    private BigDecimal cumulativeDeduction;

    @Schema(description = "生效日期")
    @ExcelProperty("生效日期")
    private LocalDate effectiveDate;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}