package cn.c2p.mes.module.backend.controller.admin.taxconfig.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "管理后台 - 个税配置导入 Excel VO")
@Data
@ExcelIgnoreUnannotated
public class TaxConfigImportExcelVO {

    @Schema(description = "区间下限(含)")
    @ExcelProperty("区间下限(含)")
    private BigDecimal minAmount;

    @Schema(description = "区间上限(不含, 空表示无穷大)")
    @ExcelProperty("区间上限(不含, NULL表示无穷大)")
    private BigDecimal maxAmount;

    @Schema(description = "税率(%)")
    @ExcelProperty("税率(%)")
    private BigDecimal taxRate;

    @Schema(description = "速算扣除数")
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

}
