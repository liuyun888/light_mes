package cn.c2p.mes.module.mes.dal.mysql.device.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 按小时聚合产量（0-23）
 */
@Data
public class MesDeviceOutputHourAggDTO {

    /** 小时 0-23 */
    private Integer hourOfDay;
    private BigDecimal qty;
}
