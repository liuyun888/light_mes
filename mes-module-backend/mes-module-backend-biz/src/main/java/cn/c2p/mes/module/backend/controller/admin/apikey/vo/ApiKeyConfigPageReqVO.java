package cn.c2p.mes.module.backend.controller.admin.apikey.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - API密钥配置分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ApiKeyConfigPageReqVO extends PageParam {

    @Schema(description = "客户标识", example = "28590")
    private String clientId;

    @Schema(description = "API密钥")
    private String apiKey;

    @Schema(description = "API密钥密文")
    private String apiSecret;

    @Schema(description = "允许的IP白名单")
    private String allowedIps;

    @Schema(description = "状态：1-启用，0-禁用", example = "2")
    private Integer status;

    @Schema(description = "密钥有效期")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] expireTime;

    @Schema(description = "每日调用次数限制")
    private Integer dailyLimit;

    @Schema(description = "今日已调用次数", example = "32227")
    private Integer todayCount;

    @Schema(description = "最后调用时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] lastCallTime;

    @Schema(description = "权限列表")
    private String permissions;

    @Schema(description = "客户名称", example = "王五")
    private String clientName;

    @Schema(description = "联系人信息")
    private String contactInfo;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}