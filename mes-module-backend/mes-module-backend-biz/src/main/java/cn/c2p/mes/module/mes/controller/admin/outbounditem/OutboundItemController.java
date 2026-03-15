package cn.c2p.mes.module.mes.controller.admin.outbounditem;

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

import cn.c2p.mes.module.mes.controller.admin.outbounditem.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.outbounditem.OutboundItemDO;
import cn.c2p.mes.module.mes.service.outbounditem.OutboundItemService;

@Tag(name = "管理后台 - 出库单明细")
@RestController
@RequestMapping("/mes/outbound-item")
@Validated
public class OutboundItemController {

    @Resource
    private OutboundItemService outboundItemService;

    @PostMapping("/create")
    @Operation(summary = "创建出库单明细")
    @PreAuthorize("@ss.hasPermission('mes:outbound-item:create')")
    public CommonResult<Long> createOutboundItem(@Valid @RequestBody OutboundItemSaveReqVO createReqVO) {
        return success(outboundItemService.createOutboundItem(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新出库单明细")
    @PreAuthorize("@ss.hasPermission('mes:outbound-item:update')")
    public CommonResult<Boolean> updateOutboundItem(@Valid @RequestBody OutboundItemSaveReqVO updateReqVO) {
        outboundItemService.updateOutboundItem(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除出库单明细")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:outbound-item:delete')")
    public CommonResult<Boolean> deleteOutboundItem(@RequestParam("id") Long id) {
        outboundItemService.deleteOutboundItem(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得出库单明细")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('mes:outbound-item:query')")
    public CommonResult<OutboundItemRespVO> getOutboundItem(@RequestParam("id") Long id) {
        OutboundItemDO outboundItem = outboundItemService.getOutboundItem(id);
        return success(BeanUtils.toBean(outboundItem, OutboundItemRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得出库单明细分页")
    @PreAuthorize("@ss.hasPermission('mes:outbound-item:query')")
    public CommonResult<PageResult<OutboundItemRespVO>> getOutboundItemPage(@Valid OutboundItemPageReqVO pageReqVO) {
        PageResult<OutboundItemDO> pageResult = outboundItemService.getOutboundItemPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, OutboundItemRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出出库单明细 Excel")
    @PreAuthorize("@ss.hasPermission('mes:outbound-item:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportOutboundItemExcel(@Valid OutboundItemPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<OutboundItemDO> list = outboundItemService.getOutboundItemPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "出库单明细.xls", "数据", OutboundItemRespVO.class,
                        BeanUtils.toBean(list, OutboundItemRespVO.class));
    }

}