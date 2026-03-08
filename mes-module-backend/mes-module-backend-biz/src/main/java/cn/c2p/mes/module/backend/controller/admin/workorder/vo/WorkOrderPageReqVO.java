package cn.c2p.mes.module.backend.controller.admin.workorder.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 轻MES-任务订单分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WorkOrderPageReqVO extends PageParam {

    @Schema(description = "任务ID (关联 backend_work_task.id)", example = "24134")
    private Long taskId;

    @Schema(description = "用户ID (关联 backend_user_info.id)", example = "6116")
    private Long userId;

    @Schema(description = "所属企业ID (冗余字段，方便查询)", example = "29446")
    private Long deptId;

    @Schema(description = "状态: 0-待签约, 1-待执行, 2-待审核, 3-待结算, 4-已完成, 5-已驳回, 6-已取消", example = "2")
    private Integer status;

    @Schema(description = "用户提交的工作成果(如文本描述、图片URL)")
    private String submitContent;

    @Schema(description = "审核/驳回原因", example = "不好")
    private String auditReason;

    @Schema(description = "订单金额快照(元)")
    private BigDecimal amount;

    @Schema(description = "领取时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] receiveTime;

    @Schema(description = "提交时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] submitTime;

    @Schema(description = "完成/审核通过时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] finishTime;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}