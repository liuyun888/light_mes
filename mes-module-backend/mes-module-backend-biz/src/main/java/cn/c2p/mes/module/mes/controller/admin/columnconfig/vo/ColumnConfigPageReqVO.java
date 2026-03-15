package cn.c2p.mes.module.mes.controller.admin.columnconfig.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 列配置（用户级别）分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ColumnConfigPageReqVO extends PageParam {

    @Schema(description = "用户ID", example = "21614")
    private Long userId;

    @Schema(description = "页面编码，如：work_order_list / task_list")
    private String pageCode;

    @Schema(description = "列配置 JSON Array，格式：[{field,label,visible,sort}]")
    private String config;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}