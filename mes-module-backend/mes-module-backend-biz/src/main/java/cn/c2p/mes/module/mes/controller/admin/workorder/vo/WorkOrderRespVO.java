package cn.c2p.mes.module.mes.controller.admin.workorder.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 生产工单 Response VO")
@Data
@ExcelIgnoreUnannotated
public class WorkOrderRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "20133")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "工单编号（租户内唯一）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("工单编号（租户内唯一）")
    private String orderNo;

    @Schema(description = "产品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "12919")
    @ExcelProperty("产品ID")
    private Long productId;

    @Schema(description = "产品名称（快照，创建时固化）", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @ExcelProperty("产品名称（快照，创建时固化）")
    private String productName;

    @Schema(description = "产品编号（快照，创建时固化）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("产品编号（快照，创建时固化）")
    private String productCode;

    @Schema(description = "工艺路线ID（快照来源，可为空）", example = "6303")
    @ExcelProperty("工艺路线ID（快照来源，可为空）")
    private Long routeId;

    @Schema(description = "工单状态：0未开始 1执行中 2已结束 3已取消", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("工单状态：0未开始 1执行中 2已结束 3已取消")
    private Integer status;

    @Schema(description = "状态名称")
    @ExcelProperty("状态名称")
    private String statusName;

    @Schema(description = "进度百分比（goodQty/planQty）")
    @ExcelProperty("进度百分比")
    private Integer progressPercent;

    @Schema(description = "是否超期未完工")
    @ExcelProperty("是否超期")
    private Boolean overdue;

    @Schema(description = "任务数量")
    @ExcelProperty("任务数量")
    private Integer taskCount;

    @Schema(description = "计划数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("计划数量")
    private BigDecimal planQty;

    @Schema(description = "累计良品数（报工汇总）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("累计良品数（报工汇总）")
    private BigDecimal goodQty;

    @Schema(description = "累计不良品数（报工汇总）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("累计不良品数（报工汇总）")
    private BigDecimal defectQty;

    @Schema(description = "计划开始时间")
    @ExcelProperty("计划开始时间")
    private LocalDateTime planStart;

    @Schema(description = "计划结束时间")
    @ExcelProperty("计划结束时间")
    private LocalDateTime planEnd;

    @Schema(description = "实际开始时间（点击 开始 时自动填充）")
    @ExcelProperty("实际开始时间（点击 开始 时自动填充）")
    private LocalDateTime actualStart;

    @Schema(description = "实际结束时间（点击 结束 时自动填充）")
    @ExcelProperty("实际结束时间（点击 结束 时自动填充）")
    private LocalDateTime actualEnd;

    @Schema(description = "工单二维码图片OSS URL（异步生成）", example = "https://www.iocoder.cn")
    @ExcelProperty("工单二维码图片OSS URL（异步生成）")
    private String qrCodeUrl;

    @Schema(description = "自定义字段 JSON Map<String,Object>")
    @ExcelProperty("自定义字段 JSON Map<String,Object>")
    private String customFields;

    @Schema(description = "备注", example = "随便")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}