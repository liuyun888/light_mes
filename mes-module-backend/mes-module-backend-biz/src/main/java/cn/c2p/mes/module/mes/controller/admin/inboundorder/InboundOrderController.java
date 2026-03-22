package cn.c2p.mes.module.mes.controller.admin.inboundorder;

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

import cn.c2p.mes.module.mes.controller.admin.inboundorder.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.inboundorder.InboundOrderDO;
import cn.c2p.mes.module.mes.service.inboundorder.InboundOrderService;

@Tag(name = "管理后台 - 入库单")
@RestController
@RequestMapping("/mes/inbound-order")
@Validated
public class InboundOrderController {

    @Resource
    private InboundOrderService inboundOrderService;

    @PostMapping("/create")
    @Operation(summary = "创建入库单")
    @PreAuthorize("@ss.hasPermission('mes:inbound-order:create')")
    public CommonResult<Long> createInboundOrder(@Valid @RequestBody InboundOrderSaveReqVO createReqVO) {
        return success(inboundOrderService.createInboundOrder(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新入库单")
    @PreAuthorize("@ss.hasPermission('mes:inbound-order:update')")
    public CommonResult<Boolean> updateInboundOrder(@Valid @RequestBody InboundOrderSaveReqVO updateReqVO) {
        inboundOrderService.updateInboundOrder(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除入库单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:inbound-order:delete')")
    public CommonResult<Boolean> deleteInboundOrder(@RequestParam("id") Long id) {
        inboundOrderService.deleteInboundOrder(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得入库单")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('mes:inbound-order:query')")
    public CommonResult<InboundOrderRespVO> getInboundOrder(@RequestParam("id") Long id) {
        InboundOrderDO inboundOrder = inboundOrderService.getInboundOrder(id);
        return success(BeanUtils.toBean(inboundOrder, InboundOrderRespVO.class));
    }

    @GetMapping("/get-detail")
    @Operation(summary = "获得入库单详情（含明细）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:inbound-order:query')")
    public CommonResult<InboundOrderDetailRespVO> getInboundOrderDetail(@RequestParam("id") Long id) {
        return success(inboundOrderService.getInboundOrderDetail(id));
    }

    @PostMapping("/approve")
    @Operation(summary = "审核通过入库单（增加库存）")
    @PreAuthorize("@ss.hasPermission('mes:inbound-order:update')")
    public CommonResult<Boolean> approveInboundOrder(@Valid @RequestBody InboundOrderApproveReqVO reqVO) {
        inboundOrderService.approveInboundOrder(reqVO.getId(), reqVO.getApproveRemark());
        return success(true);
    }

    @PostMapping("/reject")
    @Operation(summary = "驳回入库单")
    @PreAuthorize("@ss.hasPermission('mes:inbound-order:update')")
    public CommonResult<Boolean> rejectInboundOrder(@Valid @RequestBody InboundOrderRejectReqVO reqVO) {
        inboundOrderService.rejectInboundOrder(reqVO.getId(), reqVO.getApproveRemark());
        return success(true);
    }

    @GetMapping("/page")
    @Operation(summary = "获得入库单分页")
    @PreAuthorize("@ss.hasPermission('mes:inbound-order:query')")
    public CommonResult<PageResult<InboundOrderRespVO>> getInboundOrderPage(@Valid InboundOrderPageReqVO pageReqVO) {
        PageResult<InboundOrderDO> pageResult = inboundOrderService.getInboundOrderPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, InboundOrderRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出入库单 Excel")
    @PreAuthorize("@ss.hasPermission('mes:inbound-order:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportInboundOrderExcel(@Valid InboundOrderPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<InboundOrderDO> list = inboundOrderService.getInboundOrderPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "入库单.xls", "数据", InboundOrderRespVO.class,
                        BeanUtils.toBean(list, InboundOrderRespVO.class));
    }

}