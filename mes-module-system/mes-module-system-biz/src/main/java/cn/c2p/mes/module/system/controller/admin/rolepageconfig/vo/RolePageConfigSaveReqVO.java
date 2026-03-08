package cn.c2p.mes.module.system.controller.admin.rolepageconfig.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 角色页面配置新增/修改 Request VO")
@Data
public class RolePageConfigSaveReqVO {

    @Schema(description = "配置ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "6714")
    private Long id;

    @Schema(description = "角色ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "11031")
    @NotNull(message = "角色ID不能为空")
    private Long roleId;

    @Schema(description = "页面路由", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "页面路由不能为空")
    private String pageRoute;

    @Schema(description = "列表展示字段集(JSON格式存储字段名数组)")
    private String displayColumns;

    @Schema(description = "搜索条件字段集(JSON格式存储字段名数组)")
    private String searchColumns;

}