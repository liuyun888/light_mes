package cn.c2p.mes.module.mes.controller.admin.device.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class MesDeviceShiftConfigRespVO {

    private Long id;
    private Long deviceId;
    private String deviceName;
    private LocalDate workDate;
    private Integer shiftType;
    private LocalDateTime shiftStartTime;
    private LocalDateTime shiftEndTime;
    private Long workOrderId;
    private String workOrderNo;
    private Long taskId;
    private Long procedureId;
    private String procedureName;
    private Long productId;
    private String productName;
    private Long outputPointId;
    private String outputPointCode;
    private Integer counterMode;
    private Long baselineValue;
    private Long lastCounterValue;
    private BigDecimal planQty;
    private BigDecimal actualQty;
    private Integer status;
    private String endReason;
}
