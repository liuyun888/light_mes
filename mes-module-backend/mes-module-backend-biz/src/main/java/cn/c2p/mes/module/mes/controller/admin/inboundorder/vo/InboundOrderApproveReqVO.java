package cn.c2p.mes.module.mes.controller.admin.inboundorder.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 入库单审核通过 Request VO")
@Data
public class InboundOrderApproveReqVO {

    @Schema(description = "入库单ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "入库单ID不能为空")
    private Long id;

    @Schema(description = "审核备注")
    private String approveRemark;

}
