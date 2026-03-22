package cn.c2p.mes.module.mes.dal.mysql.device.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class MesDeviceOutputProcedureAggDTO {

    private Long procedureId;
    private String procedureName;
    private Integer deviceCount;
    private BigDecimal actualQty;
}
