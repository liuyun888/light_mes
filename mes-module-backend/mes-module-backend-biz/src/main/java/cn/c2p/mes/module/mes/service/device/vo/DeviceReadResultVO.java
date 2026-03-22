package cn.c2p.mes.module.mes.service.device.vo;

import lombok.Data;

@Data
public class DeviceReadResultVO {

    private Long pointId;
    private String rawValue;
    private String engValue;
    private boolean success;
    private String errorMsg;
}
