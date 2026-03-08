package cn.c2p.mes.module.backend.controller.admin.commissionflow.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 佣金流水保服 API 调用日志 Response VO")
@Data
public class CommissionFlowApiLogRespVO {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "佣金流水ID")
    private Long commissionFlowId;

    @Schema(description = "步骤序号")
    private Integer stepOrder;

    @Schema(description = "步骤名称，如：查询余额、支付")
    private String stepName;

    @Schema(description = "请求URL")
    private String url;

    @Schema(description = "请求头")
    private String requestHeaders;

    @Schema(description = "请求报文")
    private String requestBody;

    @Schema(description = "响应报文")
    private String responseBody;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
