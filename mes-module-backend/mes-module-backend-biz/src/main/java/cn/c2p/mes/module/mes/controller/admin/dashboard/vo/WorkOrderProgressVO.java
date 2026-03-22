package cn.c2p.mes.module.mes.controller.admin.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "工单进度行")
@Data
public class WorkOrderProgressVO {

    private Long id;
    private String orderNo;
    private String productName;
    private BigDecimal planQty;
    private BigDecimal goodQty;
    private BigDecimal defectQty;
    @Schema(description = "进度百分比 0-100")
    private BigDecimal progressPercent;
    private Integer status;
    private LocalDateTime planEnd;
    @Schema(description = "是否超期未完工")
    private Boolean isOverdue;

}
