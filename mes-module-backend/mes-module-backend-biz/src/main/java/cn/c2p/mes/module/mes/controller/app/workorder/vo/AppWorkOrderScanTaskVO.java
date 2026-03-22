package cn.c2p.mes.module.mes.controller.app.workorder.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "用户 App - 扫码工单工序任务")
@Data
public class AppWorkOrderScanTaskVO {

    private Long taskId;
    private Integer seq;
    private String procedureName;
    private BigDecimal planQty;
    private BigDecimal goodQty;
    private BigDecimal defectQty;
    private Integer status;
    private Integer pricingType;
    @Schema(description = "当前用户是否被指派人")
    private Boolean isAssignedToMe;
}
