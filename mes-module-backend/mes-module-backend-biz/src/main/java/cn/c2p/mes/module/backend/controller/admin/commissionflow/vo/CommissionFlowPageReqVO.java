package cn.c2p.mes.module.backend.controller.admin.commissionflow.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 轻MES-佣金流水分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CommissionFlowPageReqVO extends PageParam {

    @Schema(description = "关联订单ID", example = "5996")
    private Long orderId;

    @Schema(description = "用户ID (关联 backend_user_info.id)", example = "32458")
    private Long userId;

    @Schema(description = "付款企业ID", example = "14992")
    private Long deptId;

    @Schema(description = "应发金额")
    private BigDecimal amount;

    @Schema(description = "个税金额")
    private BigDecimal taxAmount;

    @Schema(description = "实发金额")
    private BigDecimal realAmount;

    @Schema(description = "状态: 0-待同步, 1-处理中(已推保服), 2-发放成功, 3-发放失败", example = "2")
    private Integer status;

    @Schema(description = "第三方(保服/银行)交易流水号")
    private String outTradeNo;

    @Schema(description = "发放批次号")
    private String batchNo;

    @Schema(description = "发放失败原因", example = "不对")
    private String failReason;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}