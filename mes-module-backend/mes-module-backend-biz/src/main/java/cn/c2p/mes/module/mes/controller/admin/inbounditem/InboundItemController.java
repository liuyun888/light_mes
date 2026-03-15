package cn.c2p.mes.module.mes.controller.admin.inbounditem;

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

import cn.c2p.mes.module.mes.controller.admin.inbounditem.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.inbounditem.InboundItemDO;
import cn.c2p.mes.module.mes.service.inbounditem.InboundItemService;

@Tag(name = "管理后台 - 入库单明细")
@RestController
@RequestMapping("/mes/inbound-item")
@Validated
public class InboundItemController {

    @Resource
    private InboundItemService inboundItemService;

    @PostMapping("/create")
    @Operation(summary = "创建入库单明细")
    @PreAuthorize("@ss.hasPermission('mes:inbound-item:create')")
    public CommonResult<Long> createInboundItem(@Valid @RequestBody InboundItemSaveReqVO createReqVO) {
        return success(inboundItemService.createInboundItem(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新入库单明细")
    @PreAuthorize("@ss.hasPermission('mes:inbound-item:update')")
    public CommonResult<Boolean> updateInboundItem(@Valid @RequestBody InboundItemSaveReqVO updateReqVO) {
        inboundItemService.updateInboundItem(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除入库单明细")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:inbound-item:delete')")
    public CommonResult<Boolean> deleteInboundItem(@RequestParam("id") Long id) {
        inboundItemService.deleteInboundItem(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得入库单明细")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('mes:inbound-item:query')")
    public CommonResult<InboundItemRespVO> getInboundItem(@RequestParam("id") Long id) {
        InboundItemDO inboundItem = inboundItemService.getInboundItem(id);
        return success(BeanUtils.toBean(inboundItem, InboundItemRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得入库单明细分页")
    @PreAuthorize("@ss.hasPermission('mes:inbound-item:query')")
    public CommonResult<PageResult<InboundItemRespVO>> getInboundItemPage(@Valid InboundItemPageReqVO pageReqVO) {
        PageResult<InboundItemDO> pageResult = inboundItemService.getInboundItemPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, InboundItemRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出入库单明细 Excel")
    @PreAuthorize("@ss.hasPermission('mes:inbound-item:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportInboundItemExcel(@Valid InboundItemPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<InboundItemDO> list = inboundItemService.getInboundItemPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "入库单明细.xls", "数据", InboundItemRespVO.class,
                        BeanUtils.toBean(list, InboundItemRespVO.class));
    }

}