package cn.c2p.mes.module.mes.controller.admin.record.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "报工审批通过")
@Data
public class RecordApproveReqVO {

    @NotNull(message = "报工ID不能为空")
    private Long id;

    @Schema(description = "审批备注")
    private String remark;
}
