package cn.c2p.mes.module.backend.controller.admin.commissionflow.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 佣金流水同步保服结果 Response VO")
@Data
public class CommissionFlowSyncResultRespVO {

    @Schema(description = "流水ID", example = "1")
    private Long id;

    @Schema(description = "状态: 0-待同步, 1-处理中(已推保服), 2-发放成功, 3-发放失败, 4-同步失败", example = "1")
    private Integer status;

    @Schema(description = "状态描述", example = "处理中")
    private String statusText;

    @Schema(description = "第三方(保服/银行)交易流水号")
    private String outTradeNo;

    @Schema(description = "发放失败原因")
    private String failReason;

    @Schema(description = "发放批次号")
    private String batchNo;

    @Schema(description = "保服查询接口返回的完整 JSON（用于展示）")
    private String remoteResult;

    @Schema(description = "最近一次接口调用的响应报文（如支付/创建接口的返回，用于展示最新调用结果）")
    private String latestApiResponse;
}
