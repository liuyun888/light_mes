package cn.c2p.mes.module.mes.controller.app.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "用户 App - 最近工单摘要")
@Data
public class AppRecentWorkOrderVO {

    private Long workOrderId;
    private String orderNo;
    private String productName;
    private String productSpec;
    private BigDecimal planQty;
    private BigDecimal goodQty;
    private BigDecimal progressPercent;
}
