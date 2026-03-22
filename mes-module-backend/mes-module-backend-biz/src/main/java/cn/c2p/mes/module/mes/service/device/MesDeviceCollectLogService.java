package cn.c2p.mes.module.mes.service.device;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceCollectLogPageReqVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceCollectLogRespVO;

public interface MesDeviceCollectLogService {

    PageResult<MesDeviceCollectLogRespVO> getCollectLogPage(MesDeviceCollectLogPageReqVO pageReqVO);
}
