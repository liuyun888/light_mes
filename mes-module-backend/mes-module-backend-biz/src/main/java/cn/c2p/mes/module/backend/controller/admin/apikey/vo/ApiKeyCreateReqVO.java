package cn.c2p.mes.module.backend.controller.admin.apikey.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import java.time.LocalDateTime;

/**
 * 一站式创建API密钥请求VO
 *
 * 这个VO设计的理念是"简单而完整"：
 * - 只要求必要的业务信息
 * - 技术细节（如clientId、apiKey等）由系统自动生成
 * - 可选配置项都有合理的默认值
 */
@Schema(description = "一站式创建API密钥请求")
@Data
public class ApiKeyCreateReqVO {

    @Schema(description = "客户名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "测试科技有限公司")
    @NotEmpty(message = "客户名称不能为空")
    private String clientName;

    @Schema(description = "联系人姓名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotEmpty(message = "联系人姓名不能为空")
    private String contactName;

    @Schema(description = "联系人电话", requiredMode = Schema.RequiredMode.REQUIRED, example = "13800138000")
    @NotEmpty(message = "联系人电话不能为空")
    private String contactPhone;

    @Schema(description = "联系人邮箱", requiredMode = Schema.RequiredMode.REQUIRED, example = "zhangsan@test.com")
    @NotEmpty(message = "联系人邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String contactEmail;

    @Schema(description = "申请的权限列表，逗号分隔", requiredMode = Schema.RequiredMode.REQUIRED,
            example = "CREATE,QUERY,AUDIT")
    @NotEmpty(message = "申请权限不能为空")
    private String permissions;

    @Schema(description = "允许的IP白名单，逗号分隔，不填则不限制", example = "192.168.1.100,192.168.1.101")
    private String allowedIps;

    @Schema(description = "每日调用次数限制，0表示不限制", example = "1000")
    @Min(value = 0, message = "每日限制不能小于0")
    @Max(value = 100000, message = "每日限制不能超过100000")
    private Integer dailyLimit = 1000; // 默认1000次

    @Schema(description = "密钥有效期（天），不填则默认365天", example = "365")
    @Min(value = 1, message = "有效期至少1天")
    @Max(value = 3650, message = "有效期不能超过10年")
    private Integer validityDays = 365; // 默认一年

    @Schema(description = "业务用途说明", requiredMode = Schema.RequiredMode.REQUIRED,
            example = "用于银行流水数据对接")
    @NotEmpty(message = "业务用途不能为空")
    private String businessPurpose;

    @Schema(description = "备注信息", example = "测试环境使用")
    private String remark;
}