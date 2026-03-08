package cn.c2p.mes.module.backend.controller.admin.member.vo.netsign;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Schema(description = "会员端 - 添加签署方 Request VO")
@Data
public class AddSignerReqVO {

    @Schema(description = "合同唯一编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "合同编号不能为空")
    private String contractNo;

    @Schema(description = "用户唯一识别码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "用户唯一识别码不能为空")
    private String account;
}
