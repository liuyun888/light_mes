package cn.c2p.mes.module.mes.controller.admin.report.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class WipReportRespVO {

    private Long workOrderId;
    private String orderNo;
    private String productName;
    private String productCode;
    private BigDecimal planQty;
    private BigDecimal goodQty;
    private BigDecimal defectQty;
    private LocalDateTime planStart;
    private LocalDateTime planEnd;
    private LocalDateTime actualStart;
    private LocalDateTime actualEnd;
    private Integer status;

    private List<WipTaskVO> tasks;

}
