package cn.c2p.mes.module.mes.controller.admin.task.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 工序任务（工单下每道工序对应一条记录） Response VO")
@Data
@ExcelIgnoreUnannotated
public class TaskRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "28223")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "工单ID，关联 mes_work_order.id", requiredMode = Schema.RequiredMode.REQUIRED, example = "28048")
    @ExcelProperty("工单ID，关联 mes_work_order.id")
    private Long workOrderId;

    @Schema(description = "工序ID，关联 mes_procedure.id", requiredMode = Schema.RequiredMode.REQUIRED, example = "3776")
    @ExcelProperty("工序ID，关联 mes_procedure.id")
    private Long procedureId;

    @Schema(description = "工序名称（快照，创建时固化）", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @ExcelProperty("工序名称（快照，创建时固化）")
    private String procedureName;

    @Schema(description = "工序顺序，从1开始", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("工序顺序，从1开始")
    private Integer seq;

    @Schema(description = "任务状态：0未开始 1执行中 2已结束", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("任务状态：0未开始 1执行中 2已结束")
    private Integer status;

    @Schema(description = "计价方式（冗余自工序）：1计件 2计时 3混合", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("计价方式（冗余自工序）：1计件 2计时 3混合")
    private Integer pricingType;

    @Schema(description = "计划数量（继承自工艺路线或工单）")
    @ExcelProperty("计划数量（继承自工艺路线或工单）")
    private BigDecimal planQty;

    @Schema(description = "累计良品数（报工汇总）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("累计良品数（报工汇总）")
    private BigDecimal goodQty;

    @Schema(description = "累计不良品数（报工汇总）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("累计不良品数（报工汇总）")
    private BigDecimal defectQty;

    @Schema(description = "报工数配比（继承自工序）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("报工数配比（继承自工序）")
    private BigDecimal reportRatio;

    @Schema(description = "分配人员ID列表 JSON Array<Long>")
    @ExcelProperty("分配人员ID列表 JSON Array<Long>")
    private String assigneeIds;

    @Schema(description = "计划开始时间")
    @ExcelProperty("计划开始时间")
    private LocalDateTime planStart;

    @Schema(description = "计划结束时间")
    @ExcelProperty("计划结束时间")
    private LocalDateTime planEnd;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "工单编号")
    @ExcelProperty("工单编号")
    private String workOrderNo;

    @Schema(description = "产品名称（工单快照）")
    @ExcelProperty("产品名称")
    private String productName;

    @Schema(description = "被指派人姓名，逗号分隔")
    @ExcelProperty("被指派人")
    private String assigneeNames;

    @Schema(description = "任务状态名称")
    @ExcelProperty("状态名称")
    private String statusName;

    @Schema(description = "进度百分比（良品/计划*100，保留两位）")
    @ExcelProperty("进度%")
    private BigDecimal progressPercent;

    @Schema(description = "工单状态：0未开始 1执行中 2已结束 3已取消（小程序等场景）")
    private Integer orderStatus;

}