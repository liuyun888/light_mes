package cn.c2p.mes.module.mes.controller.admin.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "工序任务执行进展")
@Data
public class TaskProgressVO {

    @Schema(description = "工序名称")
    private String procedureName;
    @Schema(description = "任务数")
    private Long taskCount;
    @Schema(description = "计划数量汇总")
    private BigDecimal planQty;
    @Schema(description = "良品汇总（时间范围内报工）")
    private BigDecimal goodQty;
    @Schema(description = "不良品汇总")
    private BigDecimal defectQty;

}
