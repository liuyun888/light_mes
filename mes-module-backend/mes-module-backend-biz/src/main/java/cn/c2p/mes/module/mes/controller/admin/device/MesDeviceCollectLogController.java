package cn.c2p.mes.module.mes.controller.admin.device;

import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceCollectLogPageReqVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceCollectLogRespVO;
import cn.c2p.mes.module.mes.service.device.MesDeviceCollectLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 设备采集日志")
@RestController
@RequestMapping("/mes/device/collect-log")
@Validated
public class MesDeviceCollectLogController {

    @Resource
    private MesDeviceCollectLogService mesDeviceCollectLogService;

    @GetMapping("/page")
    @Operation(summary = "采集日志分页")
    @PreAuthorize("@ss.hasPermission('mes:device:log:query')")
    public CommonResult<PageResult<MesDeviceCollectLogRespVO>> getPage(@Valid MesDeviceCollectLogPageReqVO pageReqVO) {
        return success(mesDeviceCollectLogService.getCollectLogPage(pageReqVO));
    }
}
