package cn.c2p.mes.module.mes.controller.app.stock;

import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.module.mes.controller.admin.product.vo.ProductPageReqVO;
import cn.c2p.mes.module.mes.controller.admin.stocktransaction.vo.StockTransactionPageReqVO;
import cn.c2p.mes.module.mes.controller.admin.stocktransaction.vo.StockTransactionRespVO;
import cn.c2p.mes.module.mes.controller.app.stock.vo.AppStockInboundReqVO;
import cn.c2p.mes.module.mes.controller.app.stock.vo.AppStockOutboundReqVO;
import cn.c2p.mes.module.mes.controller.app.stock.vo.AppStockProductRespVO;
import cn.c2p.mes.module.mes.service.stock.StockAppService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static cn.c2p.mes.framework.common.exception.enums.GlobalErrorCodeConstants.UNAUTHORIZED;
import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

import cn.c2p.mes.framework.security.core.util.SecurityFrameworkUtils;

@Tag(name = "用户 App - 库存查询")
@RestController
@RequestMapping("/mes/stock")
@Validated
public class AppStockController {

    @Resource
    private StockAppService stockAppService;

    @GetMapping("/product-page")
    @Operation(summary = "产品库存分页（只读）")
    public CommonResult<PageResult<AppStockProductRespVO>> getProductStockPage(@Valid ProductPageReqVO pageReqVO) {
        return success(stockAppService.getProductStockPage(pageReqVO));
    }

    @GetMapping("/product-by-code")
    @Operation(summary = "按产品编号查库存（扫码/手输）")
    @Parameter(name = "code", description = "产品编号", required = true)
    public CommonResult<AppStockProductRespVO> getProductByCode(@RequestParam("code") String code) {
        return success(stockAppService.getProductByCode(code));
    }

    @GetMapping("/transaction-page")
    @Operation(summary = "库存流水分页（只读）")
    public CommonResult<PageResult<StockTransactionRespVO>> getTransactionPage(@Valid StockTransactionPageReqVO pageReqVO) {
        return success(stockAppService.getStockTransactionPage(pageReqVO));
    }

    @PostMapping("/inbound")
    @Operation(summary = "创建入库单（待审核，与 PC 一致）")
    @PreAuthorize("@ss.hasPermission('mes:inbound-order:create')")
    public CommonResult<Long> inbound(@Valid @RequestBody AppStockInboundReqVO reqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            throw exception(UNAUTHORIZED);
        }
        return success(stockAppService.createInboundFromApp(reqVO, userId));
    }

    @PostMapping("/outbound")
    @Operation(summary = "创建出库单（待审核，与 PC 一致）")
    @PreAuthorize("@ss.hasPermission('mes:outbound-order:create')")
    public CommonResult<Long> outbound(@Valid @RequestBody AppStockOutboundReqVO reqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            throw exception(UNAUTHORIZED);
        }
        return success(stockAppService.createOutboundFromApp(reqVO, userId));
    }

}
