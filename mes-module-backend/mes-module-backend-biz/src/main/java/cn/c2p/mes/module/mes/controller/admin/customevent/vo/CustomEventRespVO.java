package cn.c2p.mes.module.mes.controller.admin.customevent.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 自定义事件规则（自动化触发配置） Response VO")
@Data
@ExcelIgnoreUnannotated
public class CustomEventRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "12820")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "事件规则名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @ExcelProperty("事件规则名称")
    private String name;

    @Schema(description = "状态：0停用 1启用", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("状态：0停用 1启用")
    private Integer status;

    @Schema(description = "触发表单类型：task / record", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("触发表单类型：task / record")
    private String triggerForm;

    @Schema(description = "触发条件 JSON Array，如：[{field,op,value}]", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("触发条件 JSON Array，如：[{field,op,value}]")
    private String triggerCondition;

    @Schema(description = "执行表单类型：task / work_order", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("执行表单类型：task / work_order")
    private String execForm;

    @Schema(description = "执行动作：start_task / finish_task / finish_work_order", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("执行动作：start_task / finish_task / finish_work_order")
    private String execAction;

    @Schema(description = "执行过滤：current_order / next_procedure")
    @ExcelProperty("执行过滤：current_order / next_procedure")
    private String execFilter;

    @Schema(description = "规则排序（数字小优先）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("规则排序（数字小优先）")
    private Integer sort;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}