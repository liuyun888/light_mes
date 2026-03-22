package cn.c2p.mes.module.mes.controller.admin.device.vo;

import cn.c2p.mes.framework.common.pojo.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class MesDeviceAlarmPageReqVO extends PageParam {

    private Long deviceId;
    private Integer alarmStatus;
}
