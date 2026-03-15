package cn.c2p.mes.module.mes.controller.admin.userext.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - MES用户扩展信息（虚拟用户/权限覆盖）新增/修改 Request VO")
@Data
public class UserExtSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "5666")
    private Long id;

    @Schema(description = "关联 system_user.id", requiredMode = Schema.RequiredMode.REQUIRED, example = "15615")
    @NotNull(message = "关联 system_user.id不能为空")
    private Long userId;

    @Schema(description = "是否虚拟用户：0否 1是（虚拟用户不可登录）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否虚拟用户：0否 1是（虚拟用户不可登录）不能为空")
    private Boolean isVirtual;

    @Schema(description = "小程序端权限JSON Array<String>（覆盖角色权限）")
    private String appPermissions;

    @Schema(description = "Web端权限JSON Array<String>（覆盖角色权限）")
    private String webPermissions;

}