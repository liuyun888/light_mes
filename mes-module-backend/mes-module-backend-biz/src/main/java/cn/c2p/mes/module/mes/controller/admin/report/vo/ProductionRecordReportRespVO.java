package cn.c2p.mes.module.mes.controller.admin.report.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ProductionRecordReportRespVO {

    private Long id;
    private LocalDateTime reportTime;
    private String orderNo;
    private String productName;
    private Integer orderStatus;
    private String procedureName;
    private String userName;
    private BigDecimal goodQty;
    private BigDecimal defectQty;
    private BigDecimal wageAmount;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer workMinutes;
    private Integer approveStatus;

}
