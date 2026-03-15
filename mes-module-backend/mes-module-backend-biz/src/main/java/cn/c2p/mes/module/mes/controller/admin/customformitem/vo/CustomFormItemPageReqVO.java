package cn.c2p.mes.module.mes.controller.admin.customformitem.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 自定义表单明细（每行对应一个工单）分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CustomFormItemPageReqVO extends PageParam {

    @Schema(description = "表单单据ID，关联 mes_custom_form.id", example = "23687")
    private Long formId;

    @Schema(description = "产品ID", example = "6275")
    private Long productId;

    @Schema(description = "产品名称（快照）", example = "liuyk")
    private String productName;

    @Schema(description = "计划数量")
    private BigDecimal planQty;

    @Schema(description = "生成的工单ID，关联 mes_work_order.id", example = "25845")
    private Long workOrderId;

    @Schema(description = "工单自定义字段 JSON Map<String,Object>")
    private String customFields;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}