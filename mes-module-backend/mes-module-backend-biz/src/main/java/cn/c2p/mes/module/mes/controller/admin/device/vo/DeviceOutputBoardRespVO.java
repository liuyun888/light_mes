package cn.c2p.mes.module.mes.controller.admin.device.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class DeviceOutputBoardRespVO {

    private Long deviceId;
    private String deviceName;
    private String deviceCode;
    private LocalDate workDate;
    private Long procedureId;
    private String procedureName;
    private String workOrderNo;
    private String productName;
    private BigDecimal planQty;
    private BigDecimal actualQty;
    private BigDecimal progressPercent;
    @Schema(description = "当前班次累计（若有生效班次）")
    private BigDecimal shiftActualQty;
    private Integer onlineStatus;
}
