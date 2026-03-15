package cn.c2p.mes.module.mes.controller.admin.record.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 报工记录新增/修改 Request VO")
@Data
public class RecordSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "30442")
    private Long id;

    @Schema(description = "任务ID，关联 mes_task.id", requiredMode = Schema.RequiredMode.REQUIRED, example = "25010")
    @NotNull(message = "任务ID，关联 mes_task.id不能为空")
    private Long taskId;

    @Schema(description = "工单ID（冗余，加速查询）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2955")
    @NotNull(message = "工单ID（冗余，加速查询）不能为空")
    private Long workOrderId;

    @Schema(description = "工序ID（冗余）", requiredMode = Schema.RequiredMode.REQUIRED, example = "19821")
    @NotNull(message = "工序ID（冗余）不能为空")
    private Long procedureId;

    @Schema(description = "工序名称（快照）", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @NotEmpty(message = "工序名称（快照）不能为空")
    private String procedureName;

    @Schema(description = "报工人用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "10763")
    @NotNull(message = "报工人用户ID不能为空")
    private Long userId;

    @Schema(description = "报工人姓名（快照）", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @NotEmpty(message = "报工人姓名（快照）不能为空")
    private String userName;

    @Schema(description = "计价方式：1计件 2计时 3混合", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "计价方式：1计件 2计时 3混合不能为空")
    private Integer pricingType;

    @Schema(description = "原始报工数（工人填写，配比换算前）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "原始报工数（工人填写，配比换算前）不能为空")
    private BigDecimal reportQty;

    @Schema(description = "良品数（= report_qty × report_ratio）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "良品数（= report_qty × report_ratio）不能为空")
    private BigDecimal goodQty;

    @Schema(description = "不良品数", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "不良品数不能为空")
    private BigDecimal defectQty;

    @Schema(description = "不良品明细 JSON Array<{itemId,itemName,qty}>")
    private String defectDetail;

    @Schema(description = "报工开始时间（计时工序必填）")
    private LocalDateTime startTime;

    @Schema(description = "报工结束时间（计时工序必填）")
    private LocalDateTime endTime;

    @Schema(description = "实际工作时长（分钟，由开始/结束时间自动计算）")
    private Integer workMinutes;

    @Schema(description = "计算所得工资（元）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "计算所得工资（元）不能为空")
    private BigDecimal wageAmount;

    @Schema(description = "报工照片OSS URL列表 JSON Array<String>（最多10张）")
    private String photos;

    @Schema(description = "采集数据 JSON Map<String,Object>（工序配置的采集字段值）")
    private String collectData;

    @Schema(description = "自定义字段 JSON Map<String,Object>")
    private String customFields;

    @Schema(description = "审批状态：0待审批 1已通过 2已驳回", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "审批状态：0待审批 1已通过 2已驳回不能为空")
    private Integer status;

    @Schema(description = "审批人用户ID", example = "16432")
    private Long approveUserId;

    @Schema(description = "审批时间")
    private LocalDateTime approveTime;

    @Schema(description = "审批备注（驳回原因）", example = "你说的对")
    private String approveRemark;

    @Schema(description = "报工备注", example = "你猜")
    private String remark;

}