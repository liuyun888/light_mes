package cn.c2p.mes.module.system.controller.admin.user.vo.user;

import cn.c2p.mes.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

@Data
public class UserSelectReqVO extends PageParam implements Serializable {

    @Schema(description = "登录账号")
    private String username;

    @Schema(description = "用户姓名")
    private String realName;

    @Schema(description = "机构ID")
    @NotNull(message = "机构ID不能为空")
    private Long deptId;
}
