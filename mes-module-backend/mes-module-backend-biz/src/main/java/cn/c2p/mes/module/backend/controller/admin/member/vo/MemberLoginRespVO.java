package cn.c2p.mes.module.backend.controller.admin.member.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "会员端 - 登录响应 VO")
@Data
public class MemberLoginRespVO {

    @Schema(description = "登录令牌，后续请求需在 Header 中携带 Authorization: Bearer {token}")
    private String token;

    @Schema(description = "当前登录用户信息")
    private MemberUserInfoRespVO userInfo;

    @Schema(description = "是否需要签约，true表示需要跳转到签约页面")
    private Boolean needSign;
}
