package cn.c2p.mes.module.mes.controller.admin.workorder.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 生产工单新增/修改 Request VO")
@Data
public class WorkOrderSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "20133")
    private Long id;

    @Schema(description = "工单编号（租户内唯一）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "工单编号（租户内唯一）不能为空")
    private String orderNo;

    @Schema(description = "产品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "12919")
    @NotNull(message = "产品ID不能为空")
    private Long productId;

    @Schema(description = "产品名称（快照，创建时固化）", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotEmpty(message = "产品名称（快照，创建时固化）不能为空")
    private String productName;

    @Schema(description = "产品编号（快照，创建时固化）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "产品编号（快照，创建时固化）不能为空")
    private String productCode;

    @Schema(description = "工艺路线ID（快照来源，可为空）", example = "6303")
    private Long routeId;

    @Schema(description = "工单状态：0未开始 1执行中 2已结束 3已取消", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "工单状态：0未开始 1执行中 2已结束 3已取消不能为空")
    private Integer status;

    @Schema(description = "计划数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "计划数量不能为空")
    private BigDecimal planQty;

    @Schema(description = "累计良品数（报工汇总）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "累计良品数（报工汇总）不能为空")
    private BigDecimal goodQty;

    @Schema(description = "累计不良品数（报工汇总）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "累计不良品数（报工汇总）不能为空")
    private BigDecimal defectQty;

    @Schema(description = "计划开始时间")
    private LocalDateTime planStart;

    @Schema(description = "计划结束时间")
    private LocalDateTime planEnd;

    @Schema(description = "实际开始时间（点击 开始 时自动填充）")
    private LocalDateTime actualStart;

    @Schema(description = "实际结束时间（点击 结束 时自动填充）")
    private LocalDateTime actualEnd;

    @Schema(description = "工单二维码图片OSS URL（异步生成）", example = "https://www.iocoder.cn")
    private String qrCodeUrl;

    @Schema(description = "自定义字段 JSON Map<String,Object>")
    private String customFields;

    @Schema(description = "备注", example = "随便")
    private String remark;

}