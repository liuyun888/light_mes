package cn.c2p.mes.module.mes.controller.admin.device.vo.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
public class DeviceHourlyTrendRespVO {

    private Long deviceId;
    private LocalDate workDate;
    private Long procedureId;

    /** 长度 24，下标 0-23 对应 0-23 点产量合计 */
    @Schema(description = "24 小时产量，下标与小时一致")
    private List<BigDecimal> hourlyQty = new ArrayList<>();
}
