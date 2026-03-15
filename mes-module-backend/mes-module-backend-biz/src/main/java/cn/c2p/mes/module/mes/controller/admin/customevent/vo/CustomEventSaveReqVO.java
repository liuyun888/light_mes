package cn.c2p.mes.module.mes.controller.admin.customevent.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 自定义事件规则（自动化触发配置）新增/修改 Request VO")
@Data
public class CustomEventSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "12820")
    private Long id;

    @Schema(description = "事件规则名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotEmpty(message = "事件规则名称不能为空")
    private String name;

    @Schema(description = "状态：0停用 1启用", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "状态：0停用 1启用不能为空")
    private Integer status;

    @Schema(description = "触发表单类型：task / record", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "触发表单类型：task / record不能为空")
    private String triggerForm;

    @Schema(description = "触发条件 JSON Array，如：[{field,op,value}]", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "触发条件 JSON Array，如：[{field,op,value}]不能为空")
    private String triggerCondition;

    @Schema(description = "执行表单类型：task / work_order", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "执行表单类型：task / work_order不能为空")
    private String execForm;

    @Schema(description = "执行动作：start_task / finish_task / finish_work_order", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "执行动作：start_task / finish_task / finish_work_order不能为空")
    private String execAction;

    @Schema(description = "执行过滤：current_order / next_procedure")
    private String execFilter;

    @Schema(description = "规则排序（数字小优先）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "规则排序（数字小优先）不能为空")
    private Integer sort;

}