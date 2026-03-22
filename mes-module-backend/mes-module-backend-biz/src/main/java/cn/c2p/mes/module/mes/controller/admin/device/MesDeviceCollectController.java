package cn.c2p.mes.module.mes.controller.admin.device;

import cn.c2p.mes.framework.apilog.core.annotation.ApiAccessLog;
import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.module.mes.service.device.MesDeviceCollectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static cn.c2p.mes.framework.apilog.core.enums.OperateTypeEnum.OTHER;
import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 设备采集触发")
@RestController
@RequestMapping("/mes/device/collect")
@Validated
public class MesDeviceCollectController {

    @Resource
    private MesDeviceCollectService mesDeviceCollectService;

    @PostMapping("/run")
    @Operation(summary = "立即执行一轮采集（deviceId 为空则采集全部启用设备）")
    @ApiAccessLog(operateType = OTHER)
    @PreAuthorize("@ss.hasPermission('mes:device:collect:run')")
    public CommonResult<Boolean> run(
            @Parameter(description = "设备主键，可选")
            @RequestParam(value = "deviceId", required = false) Long deviceId) {
        if (deviceId != null) {
            mesDeviceCollectService.collectDevice(deviceId);
        } else {
            mesDeviceCollectService.collectAllEnabledDevices();
        }
        return success(true);
    }
}
