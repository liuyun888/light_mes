package cn.c2p.mes.module.mes.controller.admin.device.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MesDeviceShiftEndReqVO {

    @NotNull
    @Schema(description = "班次配置 id（mes_device_shift_config.id）")
    private Long id;

    @Schema(description = "结束原因")
    private String endReason;
}
