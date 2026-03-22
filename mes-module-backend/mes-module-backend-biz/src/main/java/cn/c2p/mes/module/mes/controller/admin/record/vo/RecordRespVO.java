package cn.c2p.mes.module.mes.controller.admin.record.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 报工记录 Response VO")
@Data
@ExcelIgnoreUnannotated
public class RecordRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "30442")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "任务ID，关联 mes_task.id", requiredMode = Schema.RequiredMode.REQUIRED, example = "25010")
    @ExcelProperty("任务ID，关联 mes_task.id")
    private Long taskId;

    @Schema(description = "工单ID（冗余，加速查询）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2955")
    @ExcelProperty("工单ID（冗余，加速查询）")
    private Long workOrderId;

    @Schema(description = "工序ID（冗余）", requiredMode = Schema.RequiredMode.REQUIRED, example = "19821")
    @ExcelProperty("工序ID（冗余）")
    private Long procedureId;

    @Schema(description = "工序名称（快照）", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @ExcelProperty("工序名称（快照）")
    private String procedureName;

    @Schema(description = "报工人用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "10763")
    @ExcelProperty("报工人用户ID")
    private Long userId;

    @Schema(description = "报工人姓名（快照）", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @ExcelProperty("报工人姓名（快照）")
    private String userName;

    @Schema(description = "计价方式：1计件 2计时 3混合", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("计价方式：1计件 2计时 3混合")
    private Integer pricingType;

    @Schema(description = "原始报工数（工人填写，配比换算前）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("原始报工数（工人填写，配比换算前）")
    private BigDecimal reportQty;

    @Schema(description = "良品数（= report_qty × report_ratio）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("良品数（= report_qty × report_ratio）")
    private BigDecimal goodQty;

    @Schema(description = "不良品数", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("不良品数")
    private BigDecimal defectQty;

    @Schema(description = "不良品明细 JSON Array<{itemId,itemName,qty}>")
    @ExcelProperty("不良品明细 JSON Array<{itemId,itemName,qty}>")
    private String defectDetail;

    @Schema(description = "报工开始时间（计时工序必填）")
    @ExcelProperty("报工开始时间（计时工序必填）")
    private LocalDateTime startTime;

    @Schema(description = "报工结束时间（计时工序必填）")
    @ExcelProperty("报工结束时间（计时工序必填）")
    private LocalDateTime endTime;

    @Schema(description = "实际工作时长（分钟，由开始/结束时间自动计算）")
    @ExcelProperty("实际工作时长（分钟，由开始/结束时间自动计算）")
    private Integer workMinutes;

    @Schema(description = "计算所得工资（元）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("计算所得工资（元）")
    private BigDecimal wageAmount;

    @Schema(description = "报工照片OSS URL列表 JSON Array<String>（最多10张）")
    @ExcelProperty("报工照片OSS URL列表 JSON Array<String>（最多10张）")
    private String photos;

    @Schema(description = "采集数据 JSON Map<String,Object>（工序配置的采集字段值）")
    @ExcelProperty("采集数据 JSON Map<String,Object>（工序配置的采集字段值）")
    private String collectData;

    @Schema(description = "自定义字段 JSON Map<String,Object>")
    @ExcelProperty("自定义字段 JSON Map<String,Object>")
    private String customFields;

    @Schema(description = "审批状态：0待审批 1已通过 2已驳回", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("审批状态：0待审批 1已通过 2已驳回")
    private Integer status;

    @Schema(description = "审批人用户ID", example = "16432")
    @ExcelProperty("审批人用户ID")
    private Long approveUserId;

    @Schema(description = "审批时间")
    @ExcelProperty("审批时间")
    private LocalDateTime approveTime;

    @Schema(description = "审批备注（驳回原因）", example = "你说的对")
    @ExcelProperty("审批备注（驳回原因）")
    private String approveRemark;

    @Schema(description = "报工备注", example = "你猜")
    @ExcelProperty("报工备注")
    private String remark;

    @Schema(description = "创建时间（提交时间）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间（提交时间）")
    private LocalDateTime createTime;

    @Schema(description = "工单编号")
    @ExcelProperty("工单编号")
    private String workOrderNo;

    @Schema(description = "产品名称")
    @ExcelProperty("产品名称")
    private String productName;

    @Schema(description = "工时展示，如 2小时30分")
    @ExcelProperty("工时")
    private String workHoursDisplay;

    @Schema(description = "计价方式名称")
    @ExcelProperty("计价方式")
    private String pricingTypeName;

    @Schema(description = "审批状态名称")
    @ExcelProperty("审批状态")
    private String statusName;

}