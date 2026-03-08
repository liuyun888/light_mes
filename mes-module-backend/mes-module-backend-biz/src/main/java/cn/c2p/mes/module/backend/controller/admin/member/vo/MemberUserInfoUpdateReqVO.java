package cn.c2p.mes.module.backend.controller.admin.member.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "会员端 - 更新用户信息 Request VO")
@Data
public class MemberUserInfoUpdateReqVO {

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "真实姓名")
    private String realName;

    @Schema(description = "身份证号")
    private String idCardNumber;

    @Schema(description = "手机号（实名认证时填写，写入用户表）")
    private String mobile;

    @Schema(description = "银行卡号（发薪用）")
    private String bankCardNo;

    @Schema(description = "开户行支行名称")
    private String openBank;

    @Schema(description = "昵称（小程序头像昵称等）")
    private String nickname;

    @Schema(description = "头像 URL（小程序头像昵称等）")
    private String avatar;
}
