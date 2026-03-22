package cn.c2p.mes.module.mes.controller.admin.device;

import cn.c2p.mes.framework.apilog.core.annotation.ApiAccessLog;
import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDevicePageReqVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceRespVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceSaveReqVO;
import cn.c2p.mes.module.mes.service.device.MesDeviceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.c2p.mes.framework.apilog.core.enums.OperateTypeEnum.OTHER;
import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 设备档案")
@RestController
@RequestMapping("/mes/device")
@Validated
public class MesDeviceController {

    @Resource
    private MesDeviceService mesDeviceService;

    @PostMapping("/create")
    @Operation(summary = "创建设备")
    @PreAuthorize("@ss.hasPermission('mes:device:create')")
    public CommonResult<Long> createDevice(@Valid @RequestBody MesDeviceSaveReqVO createReqVO) {
        return success(mesDeviceService.createDevice(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新设备")
    @PreAuthorize("@ss.hasPermission('mes:device:update')")
    public CommonResult<Boolean> updateDevice(@Valid @RequestBody MesDeviceSaveReqVO updateReqVO) {
        mesDeviceService.updateDevice(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除设备")
    @Parameter(name = "id", required = true)
    @PreAuthorize("@ss.hasPermission('mes:device:delete')")
    public CommonResult<Boolean> deleteDevice(@RequestParam("id") Long id) {
        mesDeviceService.deleteDevice(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得设备")
    @PreAuthorize("@ss.hasPermission('mes:device:query')")
    public CommonResult<MesDeviceRespVO> getDevice(@RequestParam("id") Long id) {
        return success(mesDeviceService.getDevice(id));
    }

    @GetMapping("/page")
    @Operation(summary = "设备分页")
    @PreAuthorize("@ss.hasPermission('mes:device:query')")
    public CommonResult<PageResult<MesDeviceRespVO>> getDevicePage(@Valid MesDevicePageReqVO pageReqVO) {
        return success(mesDeviceService.getDevicePage(pageReqVO));
    }

    @GetMapping("/ping")
    @Operation(summary = "通过 Hsl Bridge 探测设备连通性")
    @ApiAccessLog(operateType = OTHER)
    @PreAuthorize("@ss.hasPermission('mes:device:query')")
    public CommonResult<Boolean> pingDevice(@RequestParam("id") Long id) {
        return success(mesDeviceService.pingDevice(id));
    }
}
