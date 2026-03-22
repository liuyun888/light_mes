package cn.c2p.mes.module.mes.service.device;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDevicePageReqVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceRespVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceSaveReqVO;

import jakarta.validation.Valid;

public interface MesDeviceService {

    Long createDevice(@Valid MesDeviceSaveReqVO createReqVO);

    void updateDevice(@Valid MesDeviceSaveReqVO updateReqVO);

    void deleteDevice(Long id);

    MesDeviceRespVO getDevice(Long id);

    PageResult<MesDeviceRespVO> getDevicePage(MesDevicePageReqVO pageReqVO);

    /** 通过 Bridge ping 设备，成功返回 true */
    boolean pingDevice(Long id);
}
