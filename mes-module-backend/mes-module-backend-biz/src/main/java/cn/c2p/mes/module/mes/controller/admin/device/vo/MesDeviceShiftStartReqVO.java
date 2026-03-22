package cn.c2p.mes.module.mes.controller.admin.device.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class MesDeviceShiftStartReqVO {

    @NotNull
    private Long deviceId;
    @NotNull
    private Integer shiftType;
    @NotNull
    private Long workOrderId;
    @NotNull
    private String workOrderNo;
    @NotNull
    private Long taskId;
    @NotNull
    private Long procedureId;
    @NotNull
    private String procedureName;
    @NotNull
    private Long productId;
    @NotNull
    private String productName;
    @NotNull
    private Long outputPointId;
    @Schema(description = "1累计计数 2瞬时计数")
    @NotNull
    private Integer counterMode;
    private BigDecimal planQty;
    private String remark;
}
