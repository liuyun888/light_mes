package cn.c2p.mes.module.mes.controller.admin.device.vo.dashboard;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class DeviceDailyTrendPointVO {

    private LocalDate workDate;
    private BigDecimal actualQty;
}
