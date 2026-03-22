package cn.c2p.mes.module.mes.controller.admin.device;

import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceAlarmConfirmReqVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceAlarmPageReqVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceAlarmRespVO;
import cn.c2p.mes.module.mes.service.device.MesDeviceAlarmService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 设备告警")
@RestController
@RequestMapping("/mes/device/alarm")
@Validated
public class MesDeviceAlarmController {

    @Resource
    private MesDeviceAlarmService mesDeviceAlarmService;

    @GetMapping("/page")
    @Operation(summary = "告警分页")
    @PreAuthorize("@ss.hasPermission('mes:device:alarm:query')")
    public CommonResult<PageResult<MesDeviceAlarmRespVO>> getAlarmPage(@Valid MesDeviceAlarmPageReqVO pageReqVO) {
        return success(mesDeviceAlarmService.getAlarmPage(pageReqVO));
    }

    @PutMapping("/confirm")
    @Operation(summary = "确认告警")
    @PreAuthorize("@ss.hasPermission('mes:device:alarm:update')")
    public CommonResult<Boolean> confirmAlarm(@Valid @RequestBody MesDeviceAlarmConfirmReqVO reqVO) {
        mesDeviceAlarmService.confirmAlarm(reqVO);
        return success(true);
    }
}
