package cn.c2p.mes.module.backend.controller.admin.worktask.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

@Schema(description = "管理后台 - 轻MES-任务审核 Request VO")
@Data
public class WorkTaskAuditReqVO {

    @Schema(description = "任务ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "任务ID不能为空")
    private Long id;

    @Schema(description = "审核结果：1-审核通过(已发布) 3-已关闭", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "审核结果不能为空")
    private Integer status;
}
