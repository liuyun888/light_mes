package cn.c2p.mes.module.backend.controller.admin.commissionflow.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 轻MES-佣金流水 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CommissionFlowRespVO {

    @Schema(description = "流水ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "23627")
    @ExcelProperty("流水ID")
    private Long id;

    @Schema(description = "关联订单ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "5996")
    @ExcelProperty("关联订单ID")
    private Long orderId;

    @Schema(description = "用户ID (关联 backend_user_info.id)", requiredMode = Schema.RequiredMode.REQUIRED, example = "32458")
    @ExcelProperty("用户ID (关联 backend_user_info.id)")
    private Long userId;

    @Schema(description = "付款企业ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "14992")
    @ExcelProperty("付款企业ID")
    private Long deptId;

    @Schema(description = "应发金额", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("应发金额")
    private BigDecimal amount;

    @Schema(description = "个税金额（本期个税扣除额）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("个税金额")
    private BigDecimal taxAmount;

    @Schema(description = "累计应纳税所得额 = 年度累计报酬*0.8-5000*月份")
    @ExcelProperty("累计应纳税所得额")
    private BigDecimal cumulativeTaxableAmount;

    @Schema(description = "累计应纳税额 = 累计应纳税所得额*税率")
    @ExcelProperty("累计应纳税额")
    private BigDecimal cumulativeTaxAmount;

    @Schema(description = "应纳税所得额(税前佣金)", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    @ExcelProperty("应纳税所得额")
    private BigDecimal taxableAmount;

    @Schema(description = "适用税率(%)", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    @ExcelProperty("适用税率(%)")
    private BigDecimal taxRate;

    @Schema(description = "速算扣除数", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    @ExcelProperty("速算扣除数")
    private BigDecimal quickDeduction;

    @Schema(description = "实发金额", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("实发金额")
    private BigDecimal realAmount;

    @Schema(description = "状态: 0-待同步, 1-处理中(已推保服), 2-发放成功, 3-发放失败, 4-同步失败", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("状态: 0-待同步, 1-处理中(已推保服), 2-发放成功, 3-发放失败, 4-同步失败")
    private Integer status;

    @Schema(description = "第三方(保服/银行)交易流水号")
    @ExcelProperty("第三方(保服/银行)交易流水号")
    private String outTradeNo;

    @Schema(description = "发放批次号")
    @ExcelProperty("发放批次号")
    private String batchNo;

    @Schema(description = "发放失败原因", example = "不对")
    @ExcelProperty("发放失败原因")
    private String failReason;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}