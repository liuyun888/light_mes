package cn.c2p.mes.module.mes.controller.admin.device.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MesDeviceSaveReqVO {

    @Schema(description = "主键，更新时必填")
    private Long id;

    @NotBlank
    private String name;
    @NotBlank
    private String code;
    @NotNull
    private Integer deviceType;
    @NotBlank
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
    private String remark;
}
