package cn.c2p.mes.module.mes.controller.admin.customformitem.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 自定义表单明细（每行对应一个工单） Response VO")
@Data
@ExcelIgnoreUnannotated
public class CustomFormItemRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "31754")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "表单单据ID，关联 mes_custom_form.id", requiredMode = Schema.RequiredMode.REQUIRED, example = "23687")
    @ExcelProperty("表单单据ID，关联 mes_custom_form.id")
    private Long formId;

    @Schema(description = "产品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "6275")
    @ExcelProperty("产品ID")
    private Long productId;

    @Schema(description = "产品名称（快照）", requiredMode = Schema.RequiredMode.REQUIRED, example = "liuyk")
    @ExcelProperty("产品名称（快照）")
    private String productName;

    @Schema(description = "计划数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("计划数量")
    private BigDecimal planQty;

    @Schema(description = "生成的工单ID，关联 mes_work_order.id", example = "25845")
    @ExcelProperty("生成的工单ID，关联 mes_work_order.id")
    private Long workOrderId;

    @Schema(description = "工单自定义字段 JSON Map<String,Object>")
    @ExcelProperty("工单自定义字段 JSON Map<String,Object>")
    private String customFields;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}