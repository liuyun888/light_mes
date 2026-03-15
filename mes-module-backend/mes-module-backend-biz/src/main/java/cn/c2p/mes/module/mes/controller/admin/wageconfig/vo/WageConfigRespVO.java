package cn.c2p.mes.module.mes.controller.admin.wageconfig.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 绩效工资配置（工价明细） Response VO")
@Data
@ExcelIgnoreUnannotated
public class WageConfigRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "28877")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "产品ID（维度含product时必填）", example = "21730")
    @ExcelProperty("产品ID（维度含product时必填）")
    private Long productId;

    @Schema(description = "工序ID（维度含procedure时必填）", example = "23486")
    @ExcelProperty("工序ID（维度含procedure时必填）")
    private Long procedureId;

    @Schema(description = "用户ID（维度含user时必填）", example = "26155")
    @ExcelProperty("用户ID（维度含user时必填）")
    private Long userId;

    @Schema(description = "计价方式：1计件 2计时", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("计价方式：1计件 2计时")
    private Integer pricingType;

    @Schema(description = "工资单价（元/件 或 元/小时）", requiredMode = Schema.RequiredMode.REQUIRED, example = "29128")
    @ExcelProperty("工资单价（元/件 或 元/小时）")
    private BigDecimal unitPrice;

    @Schema(description = "标准时产（个/小时），可为空")
    @ExcelProperty("标准时产（个/小时），可为空")
    private BigDecimal stdQtyPerHour;

    @Schema(description = "标准工时（分钟/个），可为空")
    @ExcelProperty("标准工时（分钟/个），可为空")
    private BigDecimal stdMinutesPerItem;

    @Schema(description = "备注", example = "你猜")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}