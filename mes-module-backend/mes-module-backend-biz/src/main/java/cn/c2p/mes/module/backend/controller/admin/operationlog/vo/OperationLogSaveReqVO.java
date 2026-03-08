package cn.c2p.mes.module.backend.controller.admin.operationlog.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 轻MES-业务操作日志新增/修改 Request VO")
@Data
public class OperationLogSaveReqVO {

    @Schema(description = "日志ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1948")
    private Long id;

    @Schema(description = "操作人ID (关联 backend_user_info.id 或 system_user.id)", requiredMode = Schema.RequiredMode.REQUIRED, example = "4184")
    @NotNull(message = "操作人ID (关联 backend_user_info.id 或 system_user.id)不能为空")
    private Long userId;

    @Schema(description = "用户类型: 1-C端工人, 2-B端管理员", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "用户类型: 1-C端工人, 2-B端管理员不能为空")
    private Integer userType;

    @Schema(description = "模块名称 (如: 任务模块, 订单模块)", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "模块名称 (如: 任务模块, 订单模块)不能为空")
    private String module;

    @Schema(description = "操作类型 (如: 领取, 提交, 审核)", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotEmpty(message = "操作类型 (如: 领取, 提交, 审核)不能为空")
    private String operateType;

    @Schema(description = "操作详细内容/备注")
    private String content;

    @Schema(description = "操作IP")
    private String ip;

}