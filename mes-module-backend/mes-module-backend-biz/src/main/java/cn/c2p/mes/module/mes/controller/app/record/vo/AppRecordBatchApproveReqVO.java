package cn.c2p.mes.module.mes.controller.app.record.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Schema(description = "用户 App - 批量审批")
@Data
public class AppRecordBatchApproveReqVO {

    @NotEmpty
    private List<Long> ids;
}
