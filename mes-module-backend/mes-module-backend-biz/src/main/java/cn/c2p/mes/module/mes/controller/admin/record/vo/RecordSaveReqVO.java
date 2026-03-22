package cn.c2p.mes.module.mes.controller.admin.record.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Schema(description = "管理后台 - 报工创建/编辑 Request VO（服务端填充工单/工序/计价等冗余字段）")
@Data
public class RecordSaveReqVO {

    @Schema(description = "主键ID，编辑时必填")
    private Long id;

    @Schema(description = "任务ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "任务ID不能为空")
    private Long taskId;

    @Schema(description = "报工人用户ID（管理员可代报）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "报工人不能为空")
    private Long userId;

    @Schema(description = "工人填写的良品原始数量（配比换算前），可与不良品二选一填写")
    private BigDecimal goodQty;

    @Schema(description = "不良品数")
    private BigDecimal defectQty;

    @Schema(description = "不良品明细")
    @Valid
    private List<DefectDetailVO> defectDetail;

    @Schema(description = "报工开始时间（计时工序必填）")
    private LocalDateTime startTime;

    @Schema(description = "报工结束时间（计时工序必填）")
    private LocalDateTime endTime;

    @Schema(description = "照片 URL 列表，最多10张")
    private List<String> photos;

    @Schema(description = "采集数据")
    private Map<String, Object> collectData;

    @Schema(description = "自定义字段")
    private Map<String, Object> customFields;

    @Schema(description = "备注")
    private String remark;
}
