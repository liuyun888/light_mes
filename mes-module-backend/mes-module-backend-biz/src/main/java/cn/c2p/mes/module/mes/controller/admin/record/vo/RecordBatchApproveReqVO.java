package cn.c2p.mes.module.mes.controller.admin.record.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Schema(description = "报工批量审批")
@Data
public class RecordBatchApproveReqVO {

    @NotEmpty(message = "报工ID列表不能为空")
    private List<Long> ids;
}
