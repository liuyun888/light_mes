package cn.c2p.mes.module.mes.service.device;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceAlarmConfirmReqVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceAlarmPageReqVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceAlarmRespVO;

import jakarta.validation.Valid;

public interface MesDeviceAlarmService {

    PageResult<MesDeviceAlarmRespVO> getAlarmPage(MesDeviceAlarmPageReqVO pageReqVO);

    void confirmAlarm(@Valid MesDeviceAlarmConfirmReqVO reqVO);
}
