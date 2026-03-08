package cn.c2p.mes.module.backend.controller.admin.member.vo.netsign;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Schema(description = "凭实名认证流水号添加个人用户请求")
@Data
public class AddPersonBySerialReqVO {

    @Schema(description = "爱签人脸活体认证返回的流水号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "实名认证流水号不能为空")
    private String serialNo;

    @Schema(description = "真实姓名（可选，同步更新到本系统用户表）")
    private String realName;

    @Schema(description = "身份证号（可选，同步更新到本系统用户表）")
    private String idCardNumber;

    @Schema(description = "手机号（可选，同步更新到本系统用户表）")
    private String mobile;

    @Schema(description = "银行卡号（必填，同步更新到本系统用户表，加密存储）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "银行卡号不能为空")
    @Pattern(regexp = "^\\d{16,19}$", message = "银行卡号需为16-19位数字")
    private String bankCardNo;

    @Schema(description = "开户行（必填，同步更新到本系统用户表）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "开户行不能为空")
    @Size(min = 2, max = 100, message = "开户行为2-100个字符")
    private String openBank;
}
