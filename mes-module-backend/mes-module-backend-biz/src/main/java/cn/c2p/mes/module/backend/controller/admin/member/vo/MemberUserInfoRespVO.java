package cn.c2p.mes.module.backend.controller.admin.member.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "会员端 - 用户信息 Response VO")
@Data
public class MemberUserInfoRespVO {

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "小程序 openId")
    private String openId;

    @Schema(description = "手机号")
    private String mobile;

    @Schema(description = "真实姓名")
    private String realName;

    @Schema(description = "身份证号（会员本人查看/修改个人时返回）")
    private String idCardNumber;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "帐号状态: 0-正常, 1-禁用")
    private Integer status;

    @Schema(description = "是否人脸实名认证通过")
    private Boolean isFaceVerified;

    @Schema(description = "是否需要签约（未填实名/身份证时为 true）")
    private Boolean needSign;

    @Schema(description = "合同编号（电子签章，为空表示未完成签约/未认证）")
    private String contractNo;

    @Schema(description = "所属部门ID（关联 system_dept.id），为空表示未分配部门，无法领取任务")
    private Long deptId;

    @Schema(description = "银行卡号（明文展示）")
    private String bankCardNo;

    @Schema(description = "开户行")
    private String openBank;
}
