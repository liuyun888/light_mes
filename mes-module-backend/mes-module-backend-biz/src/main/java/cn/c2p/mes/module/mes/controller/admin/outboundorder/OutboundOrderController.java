package cn.c2p.mes.module.mes.controller.admin.outboundorder;

import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.constraints.*;
import jakarta.validation.*;
import jakarta.servlet.http.*;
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

import cn.c2p.mes.module.mes.controller.admin.outboundorder.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.outboundorder.OutboundOrderDO;
import cn.c2p.mes.module.mes.service.outboundorder.OutboundOrderService;

@Tag(name = "管理后台 - 出库单")
@RestController
@RequestMapping("/mes/outbound-order")
@Validated
public class OutboundOrderController {

    @Resource
    private OutboundOrderService outboundOrderService;

    @PostMapping("/create")
    @Operation(summary = "创建出库单")
    @PreAuthorize("@ss.hasPermission('mes:outbound-order:create')")
    public CommonResult<Long> createOutboundOrder(@Valid @RequestBody OutboundOrderSaveReqVO createReqVO) {
        return success(outboundOrderService.createOutboundOrder(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新出库单")
    @PreAuthorize("@ss.hasPermission('mes:outbound-order:update')")
    public CommonResult<Boolean> updateOutboundOrder(@Valid @RequestBody OutboundOrderSaveReqVO updateReqVO) {
        outboundOrderService.updateOutboundOrder(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除出库单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:outbound-order:delete')")
    public CommonResult<Boolean> deleteOutboundOrder(@RequestParam("id") Long id) {
        outboundOrderService.deleteOutboundOrder(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得出库单")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('mes:outbound-order:query')")
    public CommonResult<OutboundOrderRespVO> getOutboundOrder(@RequestParam("id") Long id) {
        OutboundOrderDO outboundOrder = outboundOrderService.getOutboundOrder(id);
        return success(BeanUtils.toBean(outboundOrder, OutboundOrderRespVO.class));
    }

    @GetMapping("/get-detail")
    @Operation(summary = "获得出库单详情（含明细）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:outbound-order:query')")
    public CommonResult<OutboundOrderDetailRespVO> getOutboundOrderDetail(@RequestParam("id") Long id) {
        return success(outboundOrderService.getOutboundOrderDetail(id));
    }

    @PostMapping("/approve")
    @Operation(summary = "审核通过出库单（扣减库存）")
    @PreAuthorize("@ss.hasPermission('mes:outbound-order:update')")
    public CommonResult<Boolean> approveOutboundOrder(@Valid @RequestBody OutboundOrderApproveReqVO reqVO) {
        outboundOrderService.approveOutboundOrder(reqVO.getId(), reqVO.getApproveRemark());
        return success(true);
    }

    @PostMapping("/reject")
    @Operation(summary = "驳回出库单")
    @PreAuthorize("@ss.hasPermission('mes:outbound-order:update')")
    public CommonResult<Boolean> rejectOutboundOrder(@Valid @RequestBody OutboundOrderRejectReqVO reqVO) {
        outboundOrderService.rejectOutboundOrder(reqVO.getId(), reqVO.getApproveRemark());
        return success(true);
    }

    @GetMapping("/page")
    @Operation(summary = "获得出库单分页")
    @PreAuthorize("@ss.hasPermission('mes:outbound-order:query')")
    public CommonResult<PageResult<OutboundOrderRespVO>> getOutboundOrderPage(@Valid OutboundOrderPageReqVO pageReqVO) {
        PageResult<OutboundOrderDO> pageResult = outboundOrderService.getOutboundOrderPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, OutboundOrderRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出出库单 Excel")
    @PreAuthorize("@ss.hasPermission('mes:outbound-order:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportOutboundOrderExcel(@Valid OutboundOrderPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<OutboundOrderDO> list = outboundOrderService.getOutboundOrderPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "出库单.xls", "数据", OutboundOrderRespVO.class,
                        BeanUtils.toBean(list, OutboundOrderRespVO.class));
    }

}