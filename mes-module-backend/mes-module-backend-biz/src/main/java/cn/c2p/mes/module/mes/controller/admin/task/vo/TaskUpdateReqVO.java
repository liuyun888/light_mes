package cn.c2p.mes.module.mes.controller.admin.task.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 任务编辑（配比/计划数/时间）Request VO")
@Data
public class TaskUpdateReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "任务ID不能为空")
    private Long id;

    @Schema(description = "报工数配比，须大于0")
    @DecimalMin(value = "0.0001", message = "报工数配比须大于0")
    private BigDecimal reportRatio;

    @Schema(description = "计划数量，须大于0")
    @DecimalMin(value = "0.0001", message = "计划数量须大于0")
    private BigDecimal planQty;

    @Schema(description = "计划开始时间")
    private LocalDateTime planStart;

    @Schema(description = "计划结束时间")
    private LocalDateTime planEnd;
}
