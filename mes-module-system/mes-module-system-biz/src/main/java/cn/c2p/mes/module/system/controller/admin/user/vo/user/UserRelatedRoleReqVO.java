package cn.c2p.mes.module.system.controller.admin.user.vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "管理后台 - 用户关联角色 Request VO")
public class UserRelatedRoleReqVO {

    @Schema(description = "角色ID")
    @NotNull(message = "角色ID不能为空")
    private Long roleId;

    @Schema(description = "用户ID列表")
    @NotNull(message = "用户ID列表不能为空")
    private List<Long> userIds;
}
