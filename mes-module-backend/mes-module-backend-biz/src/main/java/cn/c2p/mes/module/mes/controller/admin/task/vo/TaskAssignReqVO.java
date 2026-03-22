package cn.c2p.mes.module.mes.controller.admin.task.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 任务分配 Request VO")
@Data
public class TaskAssignReqVO {

    @Schema(description = "任务ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "任务ID不能为空")
    private Long taskId;

    @Schema(description = "被分配用户ID列表（覆盖原分配）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "分配用户不能为空")
    private List<Long> userIds;
}
