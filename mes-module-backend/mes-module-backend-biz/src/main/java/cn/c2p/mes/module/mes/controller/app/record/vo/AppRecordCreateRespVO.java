package cn.c2p.mes.module.mes.controller.app.record.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "用户 App - 提交报工结果")
@Data
public class AppRecordCreateRespVO {

    private Long recordId;
    private BigDecimal wagePreview;
    private BigDecimal taskGoodQty;
    private BigDecimal taskPlanQty;
    @Schema(description = "任务完成进度 0-100")
    private BigDecimal progressPercent;
}
