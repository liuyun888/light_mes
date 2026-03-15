package cn.c2p.mes.module.mes.controller.admin.customevent.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 自定义事件规则（自动化触发配置）分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CustomEventPageReqVO extends PageParam {

    @Schema(description = "事件规则名称", example = "张三")
    private String name;

    @Schema(description = "状态：0停用 1启用", example = "2")
    private Integer status;

    @Schema(description = "触发表单类型：task / record")
    private String triggerForm;

    @Schema(description = "触发条件 JSON Array，如：[{field,op,value}]")
    private String triggerCondition;

    @Schema(description = "执行表单类型：task / work_order")
    private String execForm;

    @Schema(description = "执行动作：start_task / finish_task / finish_work_order")
    private String execAction;

    @Schema(description = "执行过滤：current_order / next_procedure")
    private String execFilter;

    @Schema(description = "规则排序（数字小优先）")
    private Integer sort;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}