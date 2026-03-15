package cn.c2p.mes.module.mes.controller.admin.filterscheme.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 筛选方案（APP端数据可见范围控制）分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class FilterSchemePageReqVO extends PageParam {

    @Schema(description = "方案名称", example = "张三")
    private String name;

    @Schema(description = "业务类型：1工单 2任务 3报工", example = "1")
    private Integer bizType;

    @Schema(description = "使用范围：1全部人 2指定生产人员", example = "2")
    private Integer scopeType;

    @Schema(description = "指定人员ID列表 JSON Array<Long>（scope_type=2时填写）")
    private String scopeUserIds;

    @Schema(description = "筛选条件 JSON Array<{field,op,value}>")
    private String conditions;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}