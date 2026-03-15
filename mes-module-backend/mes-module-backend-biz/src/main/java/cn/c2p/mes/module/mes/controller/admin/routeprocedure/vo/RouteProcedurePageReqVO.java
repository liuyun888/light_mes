package cn.c2p.mes.module.mes.controller.admin.routeprocedure.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 工艺路线-工序关联（有序）分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class RouteProcedurePageReqVO extends PageParam {

    @Schema(description = "工艺路线ID，关联 mes_route.id", example = "2116")
    private Long routeId;

    @Schema(description = "工序ID，关联 mes_procedure.id", example = "16303")
    private Long procedureId;

    @Schema(description = "工序顺序，从1开始")
    private Integer seq;

    @Schema(description = "该工序计划数（覆盖工单默认值，可为空）")
    private BigDecimal planQty;

    @Schema(description = "报工数配比（冗余自工序，可被工单任务覆盖）")
    private BigDecimal reportRatio;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}