package cn.c2p.mes.module.mes.controller.admin.norule.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 编号规则配置分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class NoRulePageReqVO extends PageParam {

    @Schema(description = "业务类型：work_order / inbound / outbound / product等", example = "2")
    private String bizType;

    @Schema(description = "编号前缀，如 WO / IN / OUT")
    private String prefix;

    @Schema(description = "是否包含日期：0否 1是")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private Boolean[] hasDate;

    @Schema(description = "日期格式，如 yyyyMMdd / yyyyMM")
    private String dateFormat;

    @Schema(description = "流水号长度（4位=0001-9999）")
    private Integer seqLength;

    @Schema(description = "流水号重置周期：daily（每日）/ monthly（每月）/ never（永不）")
    private String seqReset;

    @Schema(description = "预览示例（展示用，系统自动计算填充）")
    private String preview;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}