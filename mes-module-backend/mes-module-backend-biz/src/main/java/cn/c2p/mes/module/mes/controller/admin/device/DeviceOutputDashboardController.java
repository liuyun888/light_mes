package cn.c2p.mes.module.mes.controller.admin.device;

import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.module.mes.controller.admin.device.vo.DeviceOutputBoardRespVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.dashboard.DeviceDailyTrendPointVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.dashboard.DeviceHourlyTrendRespVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.dashboard.DeviceOutputProcedureBoardRespVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.dashboard.DeviceRealtimeShiftRespVO;
import cn.c2p.mes.module.mes.service.device.DeviceOutputDashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

import static cn.c2p.mes.framework.common.pojo.CommonResult.success;
import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

@Tag(name = "管理后台 - 设备产量看板")
@RestController
@RequestMapping("/mes/device/dashboard")
@Validated
public class DeviceOutputDashboardController {

    @Resource
    private DeviceOutputDashboardService deviceOutputDashboardService;

    @GetMapping("/board")
    @Operation(summary = "按设备列出产量看板（默认当天）")
    @Parameter(name = "workDate", description = "工作日，空则当天")
    @PreAuthorize("@ss.hasPermission('mes:device:dashboard:query')")
    public CommonResult<List<DeviceOutputBoardRespVO>> board(
            @RequestParam(value = "workDate", required = false)
            @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY) LocalDate workDate) {
        return success(deviceOutputDashboardService.listBoard(workDate));
    }

    @GetMapping("/by-device")
    @Operation(summary = "按设备汇总产量（与 board 数据一致）")
    @PreAuthorize("@ss.hasPermission('mes:device:dashboard:query')")
    public CommonResult<List<DeviceOutputBoardRespVO>> byDevice(
            @RequestParam(value = "workDate", required = false)
            @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY) LocalDate workDate) {
        return success(deviceOutputDashboardService.listByDevice(workDate));
    }

    @GetMapping("/by-procedure")
    @Operation(summary = "按工序汇总产量")
    @PreAuthorize("@ss.hasPermission('mes:device:dashboard:query')")
    public CommonResult<List<DeviceOutputProcedureBoardRespVO>> byProcedure(
            @RequestParam(value = "workDate", required = false)
            @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY) LocalDate workDate) {
        return success(deviceOutputDashboardService.listByProcedure(workDate));
    }

    @GetMapping("/hourly-trend")
    @Operation(summary = "每小时产量趋势（24 点）")
    @PreAuthorize("@ss.hasPermission('mes:device:dashboard:query')")
    public CommonResult<DeviceHourlyTrendRespVO> hourlyTrend(
            @RequestParam("deviceId") Long deviceId,
            @RequestParam(value = "workDate", required = false)
            @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY) LocalDate workDate,
            @RequestParam(value = "procedureId", required = false) Long procedureId) {
        return success(deviceOutputDashboardService.hourlyTrend(deviceId, workDate, procedureId));
    }

    @GetMapping("/realtime-shift")
    @Operation(summary = "实时班次状态（大屏可匿名访问）")
    @PermitAll
    public CommonResult<List<DeviceRealtimeShiftRespVO>> realtimeShift() {
        return success(deviceOutputDashboardService.realtimeShiftStatus());
    }

    @GetMapping("/daily-trend")
    @Operation(summary = "多日产量趋势")
    @PreAuthorize("@ss.hasPermission('mes:device:dashboard:query')")
    public CommonResult<List<DeviceDailyTrendPointVO>> dailyTrend(
            @RequestParam("deviceId") Long deviceId,
            @RequestParam("procedureId") Long procedureId,
            @RequestParam(value = "startDate", required = false)
            @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY) LocalDate startDate,
            @RequestParam(value = "endDate", required = false)
            @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY) LocalDate endDate) {
        return success(deviceOutputDashboardService.dailyTrend(deviceId, procedureId, startDate, endDate));
    }
}
