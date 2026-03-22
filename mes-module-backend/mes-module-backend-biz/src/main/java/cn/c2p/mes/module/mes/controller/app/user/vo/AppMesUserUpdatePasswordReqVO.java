package cn.c2p.mes.module.mes.controller.app.user.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Schema(description = "用户 App - 修改密码")
@Data
public class AppMesUserUpdatePasswordReqVO {

    @NotEmpty
    @Length(min = 4, max = 16)
    private String oldPassword;

    @NotEmpty
    @Length(min = 4, max = 16)
    private String newPassword;

    @NotEmpty
    @Length(min = 4, max = 16)
    private String confirmPassword;
}
