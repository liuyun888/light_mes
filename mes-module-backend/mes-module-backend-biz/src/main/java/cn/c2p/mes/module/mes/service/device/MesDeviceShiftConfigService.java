package cn.c2p.mes.module.mes.service.device;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceShiftConfigPageReqVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceShiftConfigRespVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceShiftEndReqVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceShiftStartReqVO;

import jakarta.validation.Valid;

public interface MesDeviceShiftConfigService {

    /**
     * 开始班次：若存在进行中班次则先自动结束并聚合日汇总，再读 PLC 基准并写入新班次。
     */
    Long startShift(@Valid MesDeviceShiftStartReqVO reqVO);

    void endShift(@Valid MesDeviceShiftEndReqVO reqVO);

    MesDeviceShiftConfigRespVO getShift(Long id);

    PageResult<MesDeviceShiftConfigRespVO> getShiftPage(MesDeviceShiftConfigPageReqVO pageReqVO);

    /**
     * 按产量流水重算并 upsert {@code mes_device_output_daily}（shift_type=4 日汇总行）。
     */
    void refreshDailyAggregate(Long deviceId, java.time.LocalDate workDate, Long procedureId);
}
