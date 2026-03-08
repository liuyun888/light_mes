package cn.c2p.mes.module.backend.controller.admin.apikey.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Schema(description = "客户申请API密钥 Request VO")
@Data
public class ApiKeyApplyReqVO {

    @Schema(description = "客户名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "测试公司")
    @NotEmpty(message = "客户名称不能为空")
    private String clientName;

    @Schema(description = "联系人姓名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotEmpty(message = "联系人姓名不能为空")
    private String contactName;

    @Schema(description = "联系人电话", requiredMode = Schema.RequiredMode.REQUIRED, example = "13800138000")
    @NotEmpty(message = "联系人电话不能为空")
    private String contactPhone;

    @Schema(description = "联系人邮箱", requiredMode = Schema.RequiredMode.REQUIRED, example = "zhangsan@example.com")
    @NotEmpty(message = "联系人邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String contactEmail;

    @Schema(description = "申请的权限列表，逗号分隔", requiredMode = Schema.RequiredMode.REQUIRED, example = "CREATE,QUERY")
    @NotEmpty(message = "申请权限不能为空")
    private String requestedPermissions;

    @Schema(description = "允许的IP白名单，逗号分隔", example = "192.168.1.100,192.168.1.101")
    private String allowedIps;

    @Schema(description = "每日调用次数限制", example = "1000")
    private Integer dailyLimit;

    @Schema(description = "申请理由", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "申请理由不能为空")
    private String applyReason;

    @Schema(description = "业务场景描述")
    private String businessScenario;
}