package cn.c2p.mes.module.mes.controller.admin.device.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MesDeviceCollectLogRespVO {

    private Long id;
    private Long deviceId;
    private String deviceName;
    private Long pointId;
    private String pointName;
    private String pointCode;
    private String rawValue;
    private String engValue;
    private String unit;
    private LocalDateTime collectTime;
    private Boolean collectSuccess;
    private String errorMsg;
    private Boolean alarmTriggered;
}
