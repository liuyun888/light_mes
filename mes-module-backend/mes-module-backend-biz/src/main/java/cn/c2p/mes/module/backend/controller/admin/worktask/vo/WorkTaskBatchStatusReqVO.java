package cn.c2p.mes.module.backend.controller.admin.worktask.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

@Schema(description = "管理后台 - 轻MES-任务批量更新状态 Request VO")
@Data
public class WorkTaskBatchStatusReqVO {

    @Schema(description = "任务ID列表", requiredMode = Schema.RequiredMode.REQUIRED, example = "[1,2,3]")
    @NotEmpty(message = "任务ID列表不能为空")
    private List<Long> ids;

    @Schema(description = "目标状态：2-已结束 3-已关闭", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "目标状态不能为空")
    private Integer status;
}
