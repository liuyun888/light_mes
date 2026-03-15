package cn.c2p.mes.module.mes.controller.admin.stocktransaction;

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

import cn.c2p.mes.module.mes.controller.admin.stocktransaction.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.stocktransaction.StockTransactionDO;
import cn.c2p.mes.module.mes.service.stocktransaction.StockTransactionService;

@Tag(name = "管理后台 - 库存收发明细流水")
@RestController
@RequestMapping("/mes/stock-transaction")
@Validated
public class StockTransactionController {

    @Resource
    private StockTransactionService stockTransactionService;

    @PostMapping("/create")
    @Operation(summary = "创建库存收发明细流水")
    @PreAuthorize("@ss.hasPermission('mes:stock-transaction:create')")
    public CommonResult<Long> createStockTransaction(@Valid @RequestBody StockTransactionSaveReqVO createReqVO) {
        return success(stockTransactionService.createStockTransaction(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新库存收发明细流水")
    @PreAuthorize("@ss.hasPermission('mes:stock-transaction:update')")
    public CommonResult<Boolean> updateStockTransaction(@Valid @RequestBody StockTransactionSaveReqVO updateReqVO) {
        stockTransactionService.updateStockTransaction(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除库存收发明细流水")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:stock-transaction:delete')")
    public CommonResult<Boolean> deleteStockTransaction(@RequestParam("id") Long id) {
        stockTransactionService.deleteStockTransaction(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得库存收发明细流水")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('mes:stock-transaction:query')")
    public CommonResult<StockTransactionRespVO> getStockTransaction(@RequestParam("id") Long id) {
        StockTransactionDO stockTransaction = stockTransactionService.getStockTransaction(id);
        return success(BeanUtils.toBean(stockTransaction, StockTransactionRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得库存收发明细流水分页")
    @PreAuthorize("@ss.hasPermission('mes:stock-transaction:query')")
    public CommonResult<PageResult<StockTransactionRespVO>> getStockTransactionPage(@Valid StockTransactionPageReqVO pageReqVO) {
        PageResult<StockTransactionDO> pageResult = stockTransactionService.getStockTransactionPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, StockTransactionRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出库存收发明细流水 Excel")
    @PreAuthorize("@ss.hasPermission('mes:stock-transaction:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportStockTransactionExcel(@Valid StockTransactionPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<StockTransactionDO> list = stockTransactionService.getStockTransactionPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "库存收发明细流水.xls", "数据", StockTransactionRespVO.class,
                        BeanUtils.toBean(list, StockTransactionRespVO.class));
    }

}