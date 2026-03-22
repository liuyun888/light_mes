package cn.c2p.mes.module.mes.controller.app.record.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户 App - 审批备注")
@Data
public class AppRecordApproveReqVO {

    @Schema(description = "审批备注")
    private String remark;
}
