package cn.c2p.mes.module.mes.controller.admin.device.vo;

import cn.c2p.mes.framework.common.pojo.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

@Data
@EqualsAndHashCode(callSuper = true)
public class MesDeviceShiftConfigPageReqVO extends PageParam {

    private Long deviceId;
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate[] workDate;
    private Integer status;
}
