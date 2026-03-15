package cn.c2p.mes.module.mes.controller.admin.routeprocedure.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 工艺路线-工序关联（有序） Response VO")
@Data
@ExcelIgnoreUnannotated
public class RouteProcedureRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "21131")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "工艺路线ID，关联 mes_route.id", requiredMode = Schema.RequiredMode.REQUIRED, example = "2116")
    @ExcelProperty("工艺路线ID，关联 mes_route.id")
    private Long routeId;

    @Schema(description = "工序ID，关联 mes_procedure.id", requiredMode = Schema.RequiredMode.REQUIRED, example = "16303")
    @ExcelProperty("工序ID，关联 mes_procedure.id")
    private Long procedureId;

    @Schema(description = "工序顺序，从1开始", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("工序顺序，从1开始")
    private Integer seq;

    @Schema(description = "该工序计划数（覆盖工单默认值，可为空）")
    @ExcelProperty("该工序计划数（覆盖工单默认值，可为空）")
    private BigDecimal planQty;

    @Schema(description = "报工数配比（冗余自工序，可被工单任务覆盖）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("报工数配比（冗余自工序，可被工单任务覆盖）")
    private BigDecimal reportRatio;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}