package cn.c2p.mes.module.mes.service.device;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDevicePointPageReqVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDevicePointRespVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDevicePointSaveReqVO;

import jakarta.validation.Valid;
import java.util.List;

public interface MesDevicePointService {

    Long createPoint(@Valid MesDevicePointSaveReqVO createReqVO);

    void updatePoint(@Valid MesDevicePointSaveReqVO updateReqVO);

    void deletePoint(Long id);

    MesDevicePointRespVO getPoint(Long id);

    PageResult<MesDevicePointRespVO> getPointPage(MesDevicePointPageReqVO pageReqVO);

    List<MesDevicePointRespVO> listByDeviceId(Long deviceId);
}
