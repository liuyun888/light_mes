package cn.c2p.mes.module.backend.controller.admin.member.vo.netsign;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Schema(description = "会员端 - 添加个人用户 Request VO")
@Data
public class AddPersonalUserReqVO {

    @Schema(description = "用户唯一识别码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "用户唯一识别码不能为空")
    private String account;

    @Schema(description = "实名认证流水号（爱签平台认证模式必传：先调爱签实名认证接口完成认证后获得）")
    private String serialNo;

    @Schema(description = "用户姓名（业务方自行认证时必传；传了 serialNo 时以认证记录为准可忽略）")
    private String name;

    @Schema(description = "身份证号（业务方自行认证时必传）")
    private String idCard;

    @Schema(description = "证件类型，1：居民身份证", example = "1")
    private Integer idCardType;

    @Schema(description = "手机号码")
    private String mobile;
}
