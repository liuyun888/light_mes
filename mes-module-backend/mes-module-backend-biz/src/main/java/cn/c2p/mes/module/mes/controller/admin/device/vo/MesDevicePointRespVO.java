package cn.c2p.mes.module.mes.controller.admin.device.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class MesDevicePointRespVO {

    private Long id;
    private Long deviceId;
    private String pointName;
    private String pointCode;
    private String address;
    private String dataType;
    private Integer stringLength;
    private String unit;
    private BigDecimal scaleFactor;
    private BigDecimal scaleOffset;
    private Boolean alarmEnabled;
    private BigDecimal alarmHigh;
    private BigDecimal alarmLow;
    private String collectField;
    private Integer pointRole;
    private String outputUnit;
    private Integer displayOrder;
    private Boolean enabled;
    private String remark;
    private LocalDateTime createTime;
}
