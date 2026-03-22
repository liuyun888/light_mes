package cn.c2p.mes.module.mes.controller.app.product;

import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.module.mes.controller.app.stock.vo.AppStockProductRespVO;
import cn.c2p.mes.module.mes.service.stock.StockAppService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

@Tag(name = "用户 App - 产品（库存选品）")
@RestController
@RequestMapping("/mes/product")
@Validated
public class AppProductController {

    @Resource
    private StockAppService stockAppService;

    @GetMapping("/stock")
    @Operation(summary = "按关键字搜索产品及当前库存（选品）")
    public CommonResult<List<AppStockProductRespVO>> stockByKeyword(
            @RequestParam("keyword") String keyword,
            @RequestParam(value = "limit", required = false) Integer limit) {
        return success(stockAppService.searchProductStockByKeyword(keyword, limit));
    }
}
