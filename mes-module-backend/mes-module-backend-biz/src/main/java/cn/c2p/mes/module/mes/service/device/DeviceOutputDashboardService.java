package cn.c2p.mes.module.mes.service.device;

import cn.c2p.mes.module.mes.controller.admin.device.vo.DeviceOutputBoardRespVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.dashboard.DeviceDailyTrendPointVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.dashboard.DeviceHourlyTrendRespVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.dashboard.DeviceOutputProcedureBoardRespVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.dashboard.DeviceRealtimeShiftRespVO;

import java.time.LocalDate;
import java.util.List;

public interface DeviceOutputDashboardService {

    /** 按设备列出指定工作日的产量看板（含进行中班次信息） */
    List<DeviceOutputBoardRespVO> listBoard(LocalDate workDate);

    /** 与 {@link #listBoard} 相同，对应文档「按设备汇总」接口 */
    List<DeviceOutputBoardRespVO> listByDevice(LocalDate workDate);

    /** 按工序汇总指定工作日各工序产量（来源：产量流水聚合） */
    List<DeviceOutputProcedureBoardRespVO> listByProcedure(LocalDate workDate);

    /** 指定设备（可选工序）在当日的每小时产量，24 个点 */
    DeviceHourlyTrendRespVO hourlyTrend(Long deviceId, LocalDate workDate, Long procedureId);

    /** 全部进行中班次 + 设备在线状态 + 进度 */
    List<DeviceRealtimeShiftRespVO> realtimeShiftStatus();

    /** 设备+工序在日期区间内的每日产量 */
    List<DeviceDailyTrendPointVO> dailyTrend(Long deviceId, Long procedureId, LocalDate startDate, LocalDate endDate);
}
