package cn.c2p.mes.module.mes.controller.admin.device.vo.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class DeviceRealtimeShiftRespVO {

    private Long shiftId;
    private Long deviceId;
    private String deviceName;
    private String deviceCode;
    private Integer onlineStatus;

    private LocalDate workDate;
    private String workOrderNo;
    private String procedureName;
    private String productName;

    private BigDecimal planQty;
    private BigDecimal actualQty;
    @Schema(description = "完成率百分比，计划为空或≤0 时不返回")
    private BigDecimal progressPercent;

    private LocalDateTime shiftStartTime;
    private Integer counterMode;
}
