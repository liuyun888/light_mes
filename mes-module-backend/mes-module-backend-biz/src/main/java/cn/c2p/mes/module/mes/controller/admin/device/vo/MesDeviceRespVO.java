package cn.c2p.mes.module.mes.controller.admin.device.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MesDeviceRespVO {

    private Long id;
    private String name;
    private String code;
    private Integer deviceType;
    private String protocolType;
    private String ipAddress;
    private Integer port;
    private Integer slaveId;
    private String extraParams;
    private String hslBridgeUrl;
    private Integer connectTimeout;
    private Integer readInterval;
    private Long procedureId;
    private String workshop;
    private Integer status;
    private Integer onlineStatus;
    private LocalDateTime lastOnlineTime;
    private String remark;
    private LocalDateTime createTime;
}
