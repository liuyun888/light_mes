package cn.c2p.mes.module.mes.controller.app.workorder;

import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.framework.security.core.util.SecurityFrameworkUtils;
import cn.c2p.mes.module.mes.controller.admin.workorder.vo.WorkOrderSaveReqVO;
import cn.c2p.mes.module.mes.controller.app.workorder.vo.AppWorkOrderCreateReqVO;
import cn.c2p.mes.module.mes.controller.app.workorder.vo.AppWorkOrderListItemVO;
import cn.c2p.mes.module.mes.controller.app.workorder.vo.AppWorkOrderScanRespVO;
import cn.c2p.mes.module.mes.service.workorder.WorkOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.c2p.mes.framework.common.exception.enums.GlobalErrorCodeConstants.UNAUTHORIZED;
import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

@Tag(name = "用户 App - 生产工单")
@RestController
@RequestMapping("/mes/work-order")
@Validated
public class AppWorkOrderController {

    @Resource
    private WorkOrderService workOrderService;

    @GetMapping("/scan/{qrContent}")
    @Operation(summary = "扫码查看执行中工单（仅返回有报工权限的工序）")
    public CommonResult<AppWorkOrderScanRespVO> scan(@PathVariable("qrContent") String qrContent) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            throw exception(UNAUTHORIZED);
        }
        return success(workOrderService.scanWorkOrderForApp(qrContent, userId));
    }

    @GetMapping("/my-list")
    @Operation(summary = "我的工单列表（默认仅执行中；可传 status 覆盖）")
    public CommonResult<List<AppWorkOrderListItemVO>> myList(@RequestParam(value = "status", required = false) Integer status) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            throw exception(UNAUTHORIZED);
        }
        return success(workOrderService.listMyWorkOrdersForApp(userId, status));
    }

    @PostMapping("/create")
    @Operation(summary = "创建工单（需具备 PC 端「工单创建」权限，如轻量管理员）")
    @PreAuthorize("@ss.hasPermission('mes:work-order:create')")
    public CommonResult<Long> create(@Valid @RequestBody AppWorkOrderCreateReqVO reqVO) {
        WorkOrderSaveReqVO save = BeanUtils.toBean(reqVO, WorkOrderSaveReqVO.class);
        save.setId(null);
        return success(workOrderService.createWorkOrder(save));
    }
}
