package cn.c2p.mes.module.backend.controller.admin.member.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Schema(description = "会员端 - 绑定手机号 Request VO")
@Data
public class BindPhoneReqVO {

    @Schema(description = "微信 getPhoneNumber 返回的 code", requiredMode = Schema.RequiredMode.REQUIRED, example = "xxx")
    @NotEmpty(message = "手机号授权 code 不能为空")
    private String phoneCode;
}
