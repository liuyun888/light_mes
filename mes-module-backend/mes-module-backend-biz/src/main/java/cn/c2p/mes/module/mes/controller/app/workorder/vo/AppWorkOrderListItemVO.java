package cn.c2p.mes.module.mes.controller.app.workorder.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "用户 App - 我的工单列表项")
@Data
public class AppWorkOrderListItemVO {

    private Long id;
    private String orderNo;
    private String productName;
    private Integer status;
    private BigDecimal planQty;
    private BigDecimal goodQty;
    private BigDecimal progressPercent;
}
