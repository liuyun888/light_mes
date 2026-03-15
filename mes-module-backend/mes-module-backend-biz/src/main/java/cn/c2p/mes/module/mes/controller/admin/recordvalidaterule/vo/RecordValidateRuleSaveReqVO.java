package cn.c2p.mes.module.mes.controller.admin.recordvalidaterule.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 报工表单提交校验规则新增/修改 Request VO")
@Data
public class RecordValidateRuleSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "19162")
    private Long id;

    @Schema(description = "规则名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotEmpty(message = "规则名称不能为空")
    private String name;

    @Schema(description = "状态：0停用 1启用", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态：0停用 1启用不能为空")
    private Integer status;

    @Schema(description = "校验表达式（支持变量：${good_qty}/${defect_qty}/${plan_qty}等）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "校验表达式（支持变量：${good_qty}/${defect_qty}/${plan_qty}等）不能为空")
    private String ruleExpr;

    @Schema(description = "校验不通过时的错误提示", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "校验不通过时的错误提示不能为空")
    private String errorMsg;

    @Schema(description = "排序（数字小优先执行）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "排序（数字小优先执行）不能为空")
    private Integer sort;

}