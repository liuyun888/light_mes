package cn.c2p.mes.module.backend.controller.admin.worktask.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 轻MES-任务分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WorkTaskPageReqVO extends PageParam {

    @Schema(description = "发布企业ID (关联 system_dept.id)", example = "9362")
    private Long deptId;

    @Schema(description = "任务标题")
    private String title;

    @Schema(description = "任务详情/描述")
    private String content;

    @Schema(description = "单价(元)", example = "30464")
    private BigDecimal price;

    @Schema(description = "总数量(人次)")
    private Integer totalNum;

    @Schema(description = "状态: 0-草稿, 1-已发布, 2-已结束, 3-已关闭", example = "1")
    private Integer status;

    @Schema(description = "截止时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] deadlineTime;

    @Schema(description = "法大大合同模板ID", example = "30734")
    private String contractTemplateId;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}