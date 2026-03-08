package cn.c2p.mes.module.backend.controller.admin.workorder.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.util.List;

@Schema(description = "管理后台 - 工单确认（客户确认完成/未完成）Request VO")
@Data
public class WorkOrderConfirmReqVO {

    @Schema(description = "订单ID（单条确认时使用）", example = "1")
    private Long id;

    @Schema(description = "订单ID列表（批量确认时使用）", example = "[1,2,3]")
    private List<Long> ids;

    @Schema(description = "是否确认完成：true-完成（生成佣金）, false-未完成/驳回", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否完成不能为空")
    private Boolean completed;

    @Schema(description = "驳回原因（completed=false 时可选）", example = "未按要求完成")
    private String auditReason;
}
