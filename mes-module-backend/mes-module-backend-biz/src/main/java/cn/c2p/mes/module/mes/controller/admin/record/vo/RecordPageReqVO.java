package cn.c2p.mes.module.mes.controller.admin.record.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 报工记录分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class RecordPageReqVO extends PageParam {

    @Schema(description = "任务ID，关联 mes_task.id", example = "25010")
    private Long taskId;

    @Schema(description = "工单编号（模糊）")
    private String workOrderNo;

    @Schema(description = "工单ID（冗余，加速查询）", example = "2955")
    private Long workOrderId;

    @Schema(description = "工序ID（冗余）", example = "19821")
    private Long procedureId;

    @Schema(description = "工序名称（快照）", example = "赵六")
    private String procedureName;

    @Schema(description = "报工人用户ID", example = "10763")
    private Long userId;

    @Schema(description = "报工人姓名（快照）", example = "王五")
    private String userName;

    @Schema(description = "计价方式：1计件 2计时 3混合", example = "2")
    private Integer pricingType;

    @Schema(description = "原始报工数（工人填写，配比换算前）")
    private BigDecimal reportQty;

    @Schema(description = "良品数（= report_qty × report_ratio）")
    private BigDecimal goodQty;

    @Schema(description = "不良品数")
    private BigDecimal defectQty;

    @Schema(description = "不良品明细 JSON Array<{itemId,itemName,qty}>")
    private String defectDetail;

    @Schema(description = "报工开始时间（计时工序必填）")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] startTime;

    @Schema(description = "报工结束时间（计时工序必填）")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] endTime;

    @Schema(description = "实际工作时长（分钟，由开始/结束时间自动计算）")
    private Integer workMinutes;

    @Schema(description = "计算所得工资（元）")
    private BigDecimal wageAmount;

    @Schema(description = "报工照片OSS URL列表 JSON Array<String>（最多10张）")
    private String photos;

    @Schema(description = "采集数据 JSON Map<String,Object>（工序配置的采集字段值）")
    private String collectData;

    @Schema(description = "自定义字段 JSON Map<String,Object>")
    private String customFields;

    @Schema(description = "审批状态：0待审批 1已通过 2已驳回", example = "1")
    private Integer status;

    @Schema(description = "审批人用户ID", example = "16432")
    private Long approveUserId;

    @Schema(description = "审批时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] approveTime;

    @Schema(description = "审批备注（驳回原因）", example = "你说的对")
    private String approveRemark;

    @Schema(description = "报工备注", example = "你猜")
    private String remark;

    @Schema(description = "创建时间（提交时间）")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}