package cn.c2p.mes.module.backend.controller.admin.commissionflow.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Schema(description = "管理后台 - 轻MES-佣金流水新增/修改 Request VO")
@Data
public class CommissionFlowSaveReqVO {

    @Schema(description = "流水ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "23627")
    private Long id;

    @Schema(description = "关联订单ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "5996")
    @NotNull(message = "关联订单ID不能为空")
    private Long orderId;

    @Schema(description = "用户ID (关联 backend_user_info.id)", requiredMode = Schema.RequiredMode.REQUIRED, example = "32458")
    @NotNull(message = "用户ID (关联 backend_user_info.id)不能为空")
    private Long userId;

    @Schema(description = "付款企业ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "14992")
    @NotNull(message = "付款企业ID不能为空")
    private Long deptId;

    @Schema(description = "应发金额", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "应发金额不能为空")
    private BigDecimal amount;

    @Schema(description = "个税金额", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "个税金额不能为空")
    private BigDecimal taxAmount;

    @Schema(description = "实发金额", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "实发金额不能为空")
    private BigDecimal realAmount;

    @Schema(description = "状态: 0-待同步, 1-处理中(已推保服), 2-发放成功, 3-发放失败", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "状态: 0-待同步, 1-处理中(已推保服), 2-发放成功, 3-发放失败不能为空")
    private Integer status;

    @Schema(description = "第三方(保服/银行)交易流水号")
    private String outTradeNo;

    @Schema(description = "发放批次号")
    private String batchNo;

    @Schema(description = "发放失败原因", example = "不对")
    private String failReason;

}