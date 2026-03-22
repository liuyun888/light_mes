package cn.c2p.mes.module.mes.controller.admin.task.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 工序任务（工单下每道工序对应一条记录）分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class TaskPageReqVO extends PageParam {

    @Schema(description = "工单ID，关联 mes_work_order.id", example = "28048")
    private Long workOrderId;

    @Schema(description = "工序ID，关联 mes_procedure.id", example = "3776")
    private Long procedureId;

    @Schema(description = "工序名称（快照，创建时固化）", example = "王五")
    private String procedureName;

    @Schema(description = "工序顺序，从1开始")
    private Integer seq;

    @Schema(description = "任务状态：0未开始 1执行中 2已结束", example = "1")
    private Integer status;

    @Schema(description = "计价方式（冗余自工序）：1计件 2计时 3混合", example = "2")
    private Integer pricingType;

    @Schema(description = "计划数量（继承自工艺路线或工单）")
    private BigDecimal planQty;

    @Schema(description = "累计良品数（报工汇总）")
    private BigDecimal goodQty;

    @Schema(description = "累计不良品数（报工汇总）")
    private BigDecimal defectQty;

    @Schema(description = "报工数配比（继承自工序）")
    private BigDecimal reportRatio;

    @Schema(description = "分配人员ID列表 JSON Array<Long>")
    private String assigneeIds;

    @Schema(description = "计划开始时间")
    private LocalDateTime planStart;

    @Schema(description = "计划结束时间")
    private LocalDateTime planEnd;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    @Schema(description = "工单编号（模糊）")
    private String workOrderNo;

    @Schema(description = "产品名称（模糊，取工单快照）")
    private String productName;

    @Schema(description = "产品规格（模糊，关联 mes_product.spec）")
    private String productSpec;

    @Schema(description = "被指派人用户ID（JSON assignee_ids 包含该用户）")
    private Long assigneeId;

    @Schema(description = "排序字段：workOrderId/seq/status/planStart/createTime/id")
    private String orderField;

    @Schema(description = "排序方式：asc / desc，默认 desc（除默认排序外）")
    private String orderType;

}