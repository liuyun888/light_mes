package cn.c2p.mes.module.mes.controller.admin.device.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MesDeviceAlarmConfirmReqVO {

    @Schema(description = "告警ID")
    @NotNull
    private Long id;
    private String confirmRemark;
}
