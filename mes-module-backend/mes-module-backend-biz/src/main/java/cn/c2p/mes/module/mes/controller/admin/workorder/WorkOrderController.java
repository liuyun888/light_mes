package cn.c2p.mes.module.mes.controller.admin.workorder;

import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.*;
import jakarta.servlet.http.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.io.IOException;

import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

import cn.c2p.mes.framework.excel.core.util.ExcelUtils;

import cn.c2p.mes.framework.apilog.core.annotation.ApiAccessLog;
import static cn.c2p.mes.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.c2p.mes.module.mes.controller.admin.workorder.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.workorder.WorkOrderDO;
import cn.c2p.mes.module.mes.service.workorder.WorkOrderService;

@Tag(name = "管理后台 - 生产工单")
@RestController
@RequestMapping("/mes/work-order")
@Validated
public class WorkOrderController {

    @Resource
    private WorkOrderService workOrderService;

    @PostMapping("/create")
    @Operation(summary = "创建生产工单")
    @PreAuthorize("@ss.hasPermission('mes:work-order:create')")
    public CommonResult<Long> createWorkOrder(@Valid @RequestBody WorkOrderSaveReqVO createReqVO) {
        return success(workOrderService.createWorkOrder(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新生产工单")
    @PreAuthorize("@ss.hasPermission('mes:work-order:update')")
    public CommonResult<Boolean> updateWorkOrder(@Valid @RequestBody WorkOrderSaveReqVO updateReqVO) {
        workOrderService.updateWorkOrder(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除生产工单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:work-order:delete')")
    public CommonResult<Boolean> deleteWorkOrder(@RequestParam("id") Long id) {
        workOrderService.deleteWorkOrder(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得生产工单")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('mes:work-order:query')")
    public CommonResult<WorkOrderRespVO> getWorkOrder(@RequestParam("id") Long id) {
        WorkOrderDO workOrder = workOrderService.getWorkOrder(id);
        return success(BeanUtils.toBean(workOrder, WorkOrderRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得生产工单分页")
    @PreAuthorize("@ss.hasPermission('mes:work-order:query')")
    public CommonResult<PageResult<WorkOrderRespVO>> getWorkOrderPage(@Valid WorkOrderPageReqVO pageReqVO) {
        PageResult<WorkOrderDO> pageResult = workOrderService.getWorkOrderPage(pageReqVO);
        PageResult<WorkOrderRespVO> respPage = BeanUtils.toBean(pageResult, WorkOrderRespVO.class);
        if (respPage.getList() != null) {
            for (WorkOrderRespVO vo : respPage.getList()) {
                vo.setStatusName(switch (vo.getStatus() != null ? vo.getStatus() : -1) {
                    case 0 -> "未开始";
                    case 1 -> "执行中";
                    case 2 -> "已结束";
                    case 3 -> "已取消";
                    default -> "未知";
                });
                // 进度
                if (vo.getPlanQty() != null && vo.getPlanQty().signum() > 0
                        && vo.getGoodQty() != null) {
                    vo.setProgressPercent(vo.getGoodQty()
                            .divide(vo.getPlanQty(), 2, RoundingMode.HALF_UP)
                            .multiply(BigDecimal.valueOf(100))
                            .intValue());
                } else {
                    vo.setProgressPercent(0);
                }
                // 超期
                boolean overdue = vo.getPlanEnd() != null
                        && vo.getPlanEnd().isBefore(LocalDateTime.now())
                        && (Objects.equals(vo.getStatus(), 0) || Objects.equals(vo.getStatus(), 1));
                vo.setOverdue(overdue);
                // taskCount 暂时不查，避免分页 N+1（后续做批量 count 聚合）
            }
        }
        return success(respPage);
    }

    @PutMapping("/start")
    @Operation(summary = "开始工单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:work-order:update')")
    public CommonResult<Boolean> startWorkOrder(@RequestParam("id") Long id) {
        workOrderService.startWorkOrder(id);
        return success(true);
    }

    @PutMapping("/recall")
    @Operation(summary = "撤回工单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:work-order:update')")
    public CommonResult<Boolean> recallWorkOrder(@RequestParam("id") Long id) {
        workOrderService.recallWorkOrder(id);
        return success(true);
    }

    @PutMapping("/finish")
    @Operation(summary = "结束工单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:work-order:update')")
    public CommonResult<Boolean> finishWorkOrder(@RequestParam("id") Long id) {
        workOrderService.finishWorkOrder(id);
        return success(true);
    }

    @PutMapping("/cancel")
    @Operation(summary = "取消工单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:work-order:update')")
    public CommonResult<Boolean> cancelWorkOrder(@RequestParam("id") Long id) {
        workOrderService.cancelWorkOrder(id);
        return success(true);
    }

    @PostMapping("/copy")
    @Operation(summary = "复制工单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:work-order:create')")
    public CommonResult<Long> copyWorkOrder(@RequestParam("id") Long id) {
        return success(workOrderService.copyWorkOrder(id));
    }

    @PutMapping("/batch-start")
    @Operation(summary = "批量开始工单")
    @PreAuthorize("@ss.hasPermission('mes:work-order:update')")
    public CommonResult<Boolean> batchStartWorkOrder(@RequestBody List<Long> ids) {
        workOrderService.batchStartWorkOrder(ids);
        return success(true);
    }

    @PutMapping("/batch-recall")
    @Operation(summary = "批量撤回工单")
    @PreAuthorize("@ss.hasPermission('mes:work-order:update')")
    public CommonResult<Boolean> batchRecallWorkOrder(@RequestBody List<Long> ids) {
        workOrderService.batchRecallWorkOrder(ids);
        return success(true);
    }

    @PutMapping("/batch-finish")
    @Operation(summary = "批量结束工单")
    @PreAuthorize("@ss.hasPermission('mes:work-order:update')")
    public CommonResult<Boolean> batchFinishWorkOrder(@RequestBody List<Long> ids) {
        workOrderService.batchFinishWorkOrder(ids);
        return success(true);
    }

    @PutMapping("/batch-cancel")
    @Operation(summary = "批量取消工单")
    @PreAuthorize("@ss.hasPermission('mes:work-order:update')")
    public CommonResult<Boolean> batchCancelWorkOrder(@RequestBody List<Long> ids) {
        workOrderService.batchCancelWorkOrder(ids);
        return success(true);
    }

    @DeleteMapping("/batch-delete")
    @Operation(summary = "批量删除工单")
    @PreAuthorize("@ss.hasPermission('mes:work-order:delete')")
    public CommonResult<Boolean> batchDeleteWorkOrder(@RequestBody List<Long> ids) {
        workOrderService.batchDeleteWorkOrder(ids);
        return success(true);
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出生产工单 Excel")
    @PreAuthorize("@ss.hasPermission('mes:work-order:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportWorkOrderExcel(@Valid WorkOrderPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<WorkOrderDO> list = workOrderService.getWorkOrderPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "生产工单.xls", "数据", WorkOrderRespVO.class,
                        BeanUtils.toBean(list, WorkOrderRespVO.class));
    }

}