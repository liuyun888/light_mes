package cn.c2p.mes.module.mes.controller.admin.task.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 工序任务（工单下每道工序对应一条记录）新增/修改 Request VO")
@Data
public class TaskSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "28223")
    private Long id;

    @Schema(description = "工单ID，关联 mes_work_order.id", requiredMode = Schema.RequiredMode.REQUIRED, example = "28048")
    @NotNull(message = "工单ID，关联 mes_work_order.id不能为空")
    private Long workOrderId;

    @Schema(description = "工序ID，关联 mes_procedure.id", requiredMode = Schema.RequiredMode.REQUIRED, example = "3776")
    @NotNull(message = "工序ID，关联 mes_procedure.id不能为空")
    private Long procedureId;

    @Schema(description = "工序名称（快照，创建时固化）", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @NotEmpty(message = "工序名称（快照，创建时固化）不能为空")
    private String procedureName;

    @Schema(description = "工序顺序，从1开始", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "工序顺序，从1开始不能为空")
    private Integer seq;

    @Schema(description = "任务状态：0未开始 1执行中 2已结束", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "任务状态：0未开始 1执行中 2已结束不能为空")
    private Integer status;

    @Schema(description = "计价方式（冗余自工序）：1计件 2计时 3混合", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "计价方式（冗余自工序）：1计件 2计时 3混合不能为空")
    private Integer pricingType;

    @Schema(description = "计划数量（继承自工艺路线或工单）")
    private BigDecimal planQty;

    @Schema(description = "累计良品数（报工汇总）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "累计良品数（报工汇总）不能为空")
    private BigDecimal goodQty;

    @Schema(description = "累计不良品数（报工汇总）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "累计不良品数（报工汇总）不能为空")
    private BigDecimal defectQty;

    @Schema(description = "报工数配比（继承自工序）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "报工数配比（继承自工序）不能为空")
    private BigDecimal reportRatio;

    @Schema(description = "分配人员ID列表 JSON Array<Long>")
    private String assigneeIds;

    @Schema(description = "计划开始时间")
    private LocalDateTime planStart;

    @Schema(description = "计划结束时间")
    private LocalDateTime planEnd;

}