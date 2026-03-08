package cn.c2p.mes.module.backend.controller.admin.apikey.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - API密钥配置 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ApiKeyConfigRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "22171")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "客户标识", requiredMode = Schema.RequiredMode.REQUIRED, example = "28590")
    @ExcelProperty("客户标识")
    private String clientId;

    @Schema(description = "API密钥", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("API密钥")
    private String apiKey;

    @Schema(description = "API密钥密文", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("API密钥密文")
    private String apiSecret;

    @Schema(description = "允许的IP白名单")
    @ExcelProperty("允许的IP白名单")
    private String allowedIps;

    @Schema(description = "状态：1-启用，0-禁用", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("状态：1-启用，0-禁用")
    private Integer status;

    @Schema(description = "密钥有效期", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("密钥有效期")
    private LocalDateTime expireTime;

    @Schema(description = "每日调用次数限制")
    @ExcelProperty("每日调用次数限制")
    private Integer dailyLimit;

    @Schema(description = "今日已调用次数", example = "32227")
    @ExcelProperty("今日已调用次数")
    private Integer todayCount;

    @Schema(description = "最后调用时间")
    @ExcelProperty("最后调用时间")
    private LocalDateTime lastCallTime;

    @Schema(description = "权限列表")
    @ExcelProperty("权限列表")
    private String permissions;

    @Schema(description = "客户名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @ExcelProperty("客户名称")
    private String clientName;

    @Schema(description = "联系人信息")
    @ExcelProperty("联系人信息")
    private String contactInfo;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}