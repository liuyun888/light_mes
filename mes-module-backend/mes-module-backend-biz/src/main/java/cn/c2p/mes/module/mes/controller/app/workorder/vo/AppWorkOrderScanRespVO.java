package cn.c2p.mes.module.mes.controller.app.workorder.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "用户 App - 扫码工单信息")
@Data
public class AppWorkOrderScanRespVO {

    private Long workOrderId;
    private String orderNo;
    private String productName;
    private String productSpec;
    private BigDecimal planQty;
    private BigDecimal goodQty;
    private BigDecimal defectQty;
    private BigDecimal progressPercent;
    private List<AppWorkOrderScanTaskVO> tasks;
}
