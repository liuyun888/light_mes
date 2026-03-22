package cn.c2p.mes.module.mes.dal.mysql.device.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class MesDeviceOutputDateAggDTO {

    private LocalDate workDate;
    private BigDecimal actualQty;
}
