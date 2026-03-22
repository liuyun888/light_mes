package cn.c2p.mes.module.mes.controller.admin.record.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "报工详情")
@Data
@EqualsAndHashCode(callSuper = true)
public class RecordDetailRespVO extends RecordRespVO {

    @Schema(description = "审批人姓名")
    private String approveUserName;
}
