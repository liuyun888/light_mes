package cn.c2p.mes.module.mes.controller.admin.workorder.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 生产工单分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WorkOrderPageReqVO extends PageParam {

    @Schema(description = "工单编号（租户内唯一）")
    private String orderNo;

    @Schema(description = "产品ID", example = "12919")
    private Long productId;

    @Schema(description = "产品名称（快照，创建时固化）", example = "张三")
    private String productName;

    @Schema(description = "产品编号（快照，创建时固化）")
    private String productCode;

    @Schema(description = "工艺路线ID（快照来源，可为空）", example = "6303")
    private Long routeId;

    @Schema(description = "工单状态：0未开始 1执行中 2已结束 3已取消", example = "2")
    private Integer status;

    @Schema(description = "计划数量")
    private BigDecimal planQty;

    @Schema(description = "累计良品数（报工汇总）")
    private BigDecimal goodQty;

    @Schema(description = "累计不良品数（报工汇总）")
    private BigDecimal defectQty;

    @Schema(description = "计划开始时间")
    private LocalDateTime planStart;

    @Schema(description = "计划结束时间")
    private LocalDateTime[] planEnd;

    @Schema(description = "实际开始时间（点 开始 时自动填充）")
    private LocalDateTime actualStart;

    @Schema(description = "实际结束时间（点击 结束 时自动填充）")
    private LocalDateTime actualEnd;

    @Schema(description = "工单二维码图片OSS URL（异步生成）", example = "https://www.iocoder.cn")
    private String qrCodeUrl;

    @Schema(description = "自定义字段 JSON Map<String,Object>")
    private String customFields;

    @Schema(description = "备注", example = "随便")
    private String remark;

    @Schema(description = "是否只看超期未完工（planEnd < 当前时间 且 status in(0,1)）")
    private Boolean overdue;

    @Schema(description = "视图类型：not_start/processing/due_3days/overdue/overdue_done/today_done/month_done")
    private String viewType;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}