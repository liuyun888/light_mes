package cn.c2p.mes.module.backend.controller.admin.apikey.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.Builder;

@Schema(description = "API密钥申请结果 Response VO")
@Data
@Builder
public class ApiKeyApplyRespVO {

    @Schema(description = "申请ID")
    private Long applyId;

    @Schema(description = "客户ID")
    private String clientId;

    @Schema(description = "API密钥")
    private String apiKey;

    @Schema(description = "API密钥密文（用于签名）")
    private String apiSecret;

    @Schema(description = "状态：0-待审核，1-已通过，2-已拒绝")
    private Integer status;

    @Schema(description = "审核备注")
    private String auditRemark;

    @Schema(description = "密钥有效期")
    private String expireTime;

    @Schema(description = "提示信息")
    private String message;
}