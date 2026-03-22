package cn.c2p.mes.module.mes.controller.admin.device.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class MesDevicePointSaveReqVO {

    private Long id;
    @NotNull
    private Long deviceId;
    @NotBlank
    private String pointName;
    @NotBlank
    private String pointCode;
    @NotBlank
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
}
