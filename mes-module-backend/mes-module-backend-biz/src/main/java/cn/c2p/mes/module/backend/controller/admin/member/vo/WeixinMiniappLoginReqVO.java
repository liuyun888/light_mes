package cn.c2p.mes.module.backend.controller.admin.member.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Schema(description = "会员端 - 微信小程序登录 Request VO")
@Data
public class WeixinMiniappLoginReqVO {

    @Schema(description = "微信 wx.login 返回的 code", requiredMode = Schema.RequiredMode.REQUIRED, example = "081aBc123")
    @NotEmpty(message = "微信登录 code 不能为空")
    private String code;

    @Schema(description = "微信 getPhoneNumber 返回的 code，可选，用于绑定/更新手机号并完成注册信息")
    private String phoneCode;
}
