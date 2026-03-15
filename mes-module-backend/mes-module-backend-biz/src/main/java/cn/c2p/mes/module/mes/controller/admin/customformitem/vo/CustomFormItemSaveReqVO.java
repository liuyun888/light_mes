package cn.c2p.mes.module.mes.controller.admin.customformitem.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Schema(description = "管理后台 - 自定义表单明细（每行对应一个工单）新增/修改 Request VO")
@Data
public class CustomFormItemSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "31754")
    private Long id;

    @Schema(description = "表单单据ID，关联 mes_custom_form.id", requiredMode = Schema.RequiredMode.REQUIRED, example = "23687")
    @NotNull(message = "表单单据ID，关联 mes_custom_form.id不能为空")
    private Long formId;

    @Schema(description = "产品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "6275")
    @NotNull(message = "产品ID不能为空")
    private Long productId;

    @Schema(description = "产品名称（快照）", requiredMode = Schema.RequiredMode.REQUIRED, example = "liuyk")
    @NotEmpty(message = "产品名称（快照）不能为空")
    private String productName;

    @Schema(description = "计划数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "计划数量不能为空")
    private BigDecimal planQty;

    @Schema(description = "生成的工单ID，关联 mes_work_order.id", example = "25845")
    private Long workOrderId;

    @Schema(description = "工单自定义字段 JSON Map<String,Object>")
    private String customFields;

}