package cn.c2p.mes.module.backend.controller.admin.workorder.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 轻MES-任务订单新增/修改 Request VO")
@Data
public class WorkOrderSaveReqVO {

    @Schema(description = "订单ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "10315")
    private Long id;

    @Schema(description = "任务ID (关联 backend_work_task.id)", requiredMode = Schema.RequiredMode.REQUIRED, example = "24134")
    @NotNull(message = "任务ID (关联 backend_work_task.id)不能为空")
    private Long taskId;

    @Schema(description = "用户ID (关联 backend_user_info.id)", requiredMode = Schema.RequiredMode.REQUIRED, example = "6116")
    @NotNull(message = "用户ID (关联 backend_user_info.id)不能为空")
    private Long userId;

    @Schema(description = "所属企业ID (冗余字段，方便查询)", requiredMode = Schema.RequiredMode.REQUIRED, example = "29446")
    @NotNull(message = "所属企业ID (冗余字段，方便查询)不能为空")
    private Long deptId;

    @Schema(description = "状态: 0-待签约, 1-待执行, 2-待审核, 3-待结算, 4-已完成, 5-已驳回, 6-已取消", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "状态: 0-待签约, 1-待执行, 2-待审核, 3-待结算, 4-已完成, 5-已驳回, 6-已取消不能为空")
    private Integer status;

    @Schema(description = "用户提交的工作成果(如文本描述、图片URL)")
    private String submitContent;

    @Schema(description = "审核/驳回原因", example = "不好")
    private String auditReason;

    @Schema(description = "订单金额快照(元)", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "订单金额快照(元)不能为空")
    private BigDecimal amount;

    @Schema(description = "领取时间")
    private LocalDateTime receiveTime;

    @Schema(description = "提交时间")
    private LocalDateTime submitTime;

    @Schema(description = "完成/审核通过时间")
    private LocalDateTime finishTime;

}