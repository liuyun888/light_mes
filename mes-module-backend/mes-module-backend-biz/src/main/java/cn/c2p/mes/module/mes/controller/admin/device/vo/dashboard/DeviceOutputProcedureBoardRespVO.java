package cn.c2p.mes.module.mes.controller.admin.device.vo.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class DeviceOutputProcedureBoardRespVO {

    private Long procedureId;
    private String procedureName;
    @Schema(description = "当日有产量的设备数（去重）")
    private Integer deviceCount;
    private BigDecimal actualQty;
}
