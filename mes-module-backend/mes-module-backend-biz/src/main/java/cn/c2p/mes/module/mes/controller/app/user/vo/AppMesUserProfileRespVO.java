package cn.c2p.mes.module.mes.controller.app.user.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户 App - 个人信息")
@Data
public class AppMesUserProfileRespVO {

    private Long id;
    private String nickname;
    private String mobile;
    private String avatar;
    private Integer status;
}
