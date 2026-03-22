package cn.c2p.mes.module.mes.controller.admin.device;

import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDevicePointPageReqVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDevicePointRespVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDevicePointSaveReqVO;
import cn.c2p.mes.module.mes.service.device.MesDevicePointService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 设备采集点")
@RestController
@RequestMapping("/mes/device/point")
@Validated
public class MesDevicePointController {

    @Resource
    private MesDevicePointService mesDevicePointService;

    @PostMapping("/create")
    @Operation(summary = "创建采集点")
    @PreAuthorize("@ss.hasPermission('mes:device:point:create')")
    public CommonResult<Long> createPoint(@Valid @RequestBody MesDevicePointSaveReqVO createReqVO) {
        return success(mesDevicePointService.createPoint(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新采集点")
    @PreAuthorize("@ss.hasPermission('mes:device:point:update')")
    public CommonResult<Boolean> updatePoint(@Valid @RequestBody MesDevicePointSaveReqVO updateReqVO) {
        mesDevicePointService.updatePoint(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除采集点")
    @PreAuthorize("@ss.hasPermission('mes:device:point:delete')")
    public CommonResult<Boolean> deletePoint(@RequestParam("id") Long id) {
        mesDevicePointService.deletePoint(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得采集点")
    @PreAuthorize("@ss.hasPermission('mes:device:point:query')")
    public CommonResult<MesDevicePointRespVO> getPoint(@RequestParam("id") Long id) {
        return success(mesDevicePointService.getPoint(id));
    }

    @GetMapping("/page")
    @Operation(summary = "采集点分页")
    @PreAuthorize("@ss.hasPermission('mes:device:point:query')")
    public CommonResult<PageResult<MesDevicePointRespVO>> getPointPage(@Valid MesDevicePointPageReqVO pageReqVO) {
        return success(mesDevicePointService.getPointPage(pageReqVO));
    }

    @GetMapping("/list-by-device")
    @Operation(summary = "按设备列出全部采集点")
    @Parameter(name = "deviceId", required = true)
    @PreAuthorize("@ss.hasPermission('mes:device:point:query')")
    public CommonResult<List<MesDevicePointRespVO>> listByDevice(@RequestParam("deviceId") Long deviceId) {
        return success(mesDevicePointService.listByDeviceId(deviceId));
    }
}
