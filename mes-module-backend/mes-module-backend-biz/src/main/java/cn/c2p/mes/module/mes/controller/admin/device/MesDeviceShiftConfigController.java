package cn.c2p.mes.module.mes.controller.admin.device;

import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceShiftConfigPageReqVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceShiftConfigRespVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceShiftEndReqVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceShiftStartReqVO;
import cn.c2p.mes.module.mes.service.device.MesDeviceShiftConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

import static cn.c2p.mes.framework.common.pojo.CommonResult.success;
import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

@Tag(name = "管理后台 - 设备班次工序")
@RestController
@RequestMapping("/mes/device/shift")
@Validated
public class MesDeviceShiftConfigController {

    @Resource
    private MesDeviceShiftConfigService mesDeviceShiftConfigService;

    @PostMapping("/start")
    @Operation(summary = "开始班次（读 PLC 基准；若有进行中班次则先结束并聚合日汇总）")
    @PreAuthorize("@ss.hasPermission('mes:device:shift:create')")
    public CommonResult<Long> startShift(@Valid @RequestBody MesDeviceShiftStartReqVO reqVO) {
        return success(mesDeviceShiftConfigService.startShift(reqVO));
    }

    @PutMapping("/end")
    @Operation(summary = "结束班次并聚合日汇总")
    @PreAuthorize("@ss.hasPermission('mes:device:shift:update')")
    public CommonResult<Boolean> endShift(@Valid @RequestBody MesDeviceShiftEndReqVO reqVO) {
        mesDeviceShiftConfigService.endShift(reqVO);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得班次配置")
    @PreAuthorize("@ss.hasPermission('mes:device:shift:query')")
    public CommonResult<MesDeviceShiftConfigRespVO> getShift(@RequestParam("id") Long id) {
        return success(mesDeviceShiftConfigService.getShift(id));
    }

    @GetMapping("/page")
    @Operation(summary = "班次配置分页")
    @PreAuthorize("@ss.hasPermission('mes:device:shift:query')")
    public CommonResult<PageResult<MesDeviceShiftConfigRespVO>> getShiftPage(@Valid MesDeviceShiftConfigPageReqVO pageReqVO) {
        return success(mesDeviceShiftConfigService.getShiftPage(pageReqVO));
    }

    @PostMapping("/refresh-daily")
    @Operation(summary = "按流水重算指定设备+工作日+工序的日汇总行（shift_type=4）")
    @PreAuthorize("@ss.hasPermission('mes:device:shift:update')")
    public CommonResult<Boolean> refreshDaily(
            @RequestParam("deviceId") Long deviceId,
            @RequestParam("workDate") @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY) LocalDate workDate,
            @RequestParam("procedureId") Long procedureId) {
        mesDeviceShiftConfigService.refreshDailyAggregate(deviceId, workDate, procedureId);
        return success(true);
    }
}
