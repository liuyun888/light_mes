package cn.c2p.mes.module.mes.controller.admin.recordvalidaterule.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 报工表单提交校验规则 Response VO")
@Data
@ExcelIgnoreUnannotated
public class RecordValidateRuleRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "19162")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "规则名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @ExcelProperty("规则名称")
    private String name;

    @Schema(description = "状态：0停用 1启用", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("状态：0停用 1启用")
    private Integer status;

    @Schema(description = "校验表达式（支持变量：${good_qty}/${defect_qty}/${plan_qty}等）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("校验表达式（支持变量：${good_qty}/${defect_qty}/${plan_qty}等）")
    private String ruleExpr;

    @Schema(description = "校验不通过时的错误提示", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("校验不通过时的错误提示")
    private String errorMsg;

    @Schema(description = "排序（数字小优先执行）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("排序（数字小优先执行）")
    private Integer sort;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}