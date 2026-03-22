package cn.c2p.mes.module.mes.controller.admin.device.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MesDeviceAlarmRespVO {

    private Long id;
    private Long deviceId;
    private String deviceName;
    private Long pointId;
    private String pointName;
    private Integer alarmType;
    private String alarmValue;
    private String thresholdValue;
    private LocalDateTime alarmTime;
    private LocalDateTime recoverTime;
    private Integer alarmStatus;
    private Long confirmUserId;
    private LocalDateTime confirmTime;
    private String confirmRemark;
}
