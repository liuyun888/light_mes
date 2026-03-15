package cn.c2p.mes.module.mes.controller.admin.routeprocedure.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Schema(description = "管理后台 - 工艺路线-工序关联（有序）新增/修改 Request VO")
@Data
public class RouteProcedureSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "21131")
    private Long id;

    @Schema(description = "工艺路线ID，关联 mes_route.id", requiredMode = Schema.RequiredMode.REQUIRED, example = "2116")
    @NotNull(message = "工艺路线ID，关联 mes_route.id不能为空")
    private Long routeId;

    @Schema(description = "工序ID，关联 mes_procedure.id", requiredMode = Schema.RequiredMode.REQUIRED, example = "16303")
    @NotNull(message = "工序ID，关联 mes_procedure.id不能为空")
    private Long procedureId;

    @Schema(description = "工序顺序，从1开始", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "工序顺序，从1开始不能为空")
    private Integer seq;

    @Schema(description = "该工序计划数（覆盖工单默认值，可为空）")
    private BigDecimal planQty;

    @Schema(description = "报工数配比（冗余自工序，可被工单任务覆盖）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "报工数配比（冗余自工序，可被工单任务覆盖）不能为空")
    private BigDecimal reportRatio;

}