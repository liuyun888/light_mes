package cn.c2p.mes.module.mes.controller.admin.columnconfig.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 列配置（用户级别）新增/修改 Request VO")
@Data
public class ColumnConfigSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "21878")
    private Long id;

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "21614")
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @Schema(description = "页面编码，如：work_order_list / task_list", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "页面编码，如：work_order_list / task_list不能为空")
    private String pageCode;

    @Schema(description = "列配置 JSON Array，格式：[{field,label,visible,sort}]", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "列配置 JSON Array，格式：[{field,label,visible,sort}]不能为空")
    private String config;

}