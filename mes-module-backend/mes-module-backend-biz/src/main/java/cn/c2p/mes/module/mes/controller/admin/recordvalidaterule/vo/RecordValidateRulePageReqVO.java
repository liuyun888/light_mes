package cn.c2p.mes.module.mes.controller.admin.recordvalidaterule.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 报工表单提交校验规则分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class RecordValidateRulePageReqVO extends PageParam {

    @Schema(description = "规则名称", example = "张三")
    private String name;

    @Schema(description = "状态：0停用 1启用", example = "1")
    private Integer status;

    @Schema(description = "校验表达式（支持变量：${good_qty}/${defect_qty}/${plan_qty}等）")
    private String ruleExpr;

    @Schema(description = "校验不通过时的错误提示")
    private String errorMsg;

    @Schema(description = "排序（数字小优先执行）")
    private Integer sort;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}