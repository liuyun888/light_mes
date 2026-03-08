package cn.c2p.mes.module.backend.controller.admin.apikey.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - API密钥配置新增/修改 Request VO")
@Data
public class ApiKeyConfigSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "22171")
    private Long id;

    @Schema(description = "客户标识", requiredMode = Schema.RequiredMode.REQUIRED, example = "28590")
    @NotEmpty(message = "客户标识不能为空")
    private String clientId;

    @Schema(description = "API密钥", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "API密钥不能为空")
    private String apiKey;

    @Schema(description = "API密钥密文", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "API密钥密文不能为空")
    private String apiSecret;

    @Schema(description = "允许的IP白名单")
    private String allowedIps;

    @Schema(description = "状态：1-启用，0-禁用", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "状态：1-启用，0-禁用不能为空")
    private Integer status;

    @Schema(description = "密钥有效期", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "密钥有效期不能为空")
    private LocalDateTime expireTime;

    @Schema(description = "每日调用次数限制")
    private Integer dailyLimit;

    @Schema(description = "今日已调用次数", example = "32227")
    private Integer todayCount;

    @Schema(description = "最后调用时间")
    private LocalDateTime lastCallTime;

    @Schema(description = "权限列表")
    private String permissions;

    @Schema(description = "客户名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @NotEmpty(message = "客户名称不能为空")
    private String clientName;

    @Schema(description = "联系人信息")
    private String contactInfo;

}