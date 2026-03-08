package cn.c2p.mes.module.backend.controller.admin.apikey.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.Builder;
import java.time.LocalDateTime;

/**
 * API密钥创建成功响应VO
 *
 * 这个响应包含了客户端集成所需的完整信息：
 * - 认证凭据（clientId、apiKey、apiSecret）
 * - 配置信息（权限、限制等）
 * - 重要提示信息
 */
@Schema(description = "API密钥创建成功响应")
@Data
@Builder
public class ApiKeyCreateRespVO {

    @Schema(description = "配置ID，用于后续管理操作")
    private Long configId;

    @Schema(description = "客户标识，API调用时的身份标识")
    private String clientId;

    @Schema(description = "API密钥，用于身份验证")
    private String apiKey;

    @Schema(description = "API密钥密文，用于签名计算（请妥善保管）")
    private String apiSecret;

    @Schema(description = "客户名称")
    private String clientName;

    @Schema(description = "分配的权限列表")
    private String permissions;

    @Schema(description = "IP白名单限制")
    private String allowedIps;

    @Schema(description = "每日调用次数限制")
    private Integer dailyLimit;

    @Schema(description = "密钥状态：1-启用，0-禁用")
    private Integer status;

    @Schema(description = "密钥有效期")
    private LocalDateTime expireTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "重要提示信息")
    private String importantNotice;

    @Schema(description = "API接口文档地址")
    private String documentUrl;
}