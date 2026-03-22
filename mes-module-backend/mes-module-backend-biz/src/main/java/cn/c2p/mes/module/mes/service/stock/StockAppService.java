package cn.c2p.mes.module.mes.service.stock;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.module.mes.controller.admin.product.vo.ProductPageReqVO;
import cn.c2p.mes.module.mes.controller.admin.stocktransaction.vo.StockTransactionPageReqVO;
import cn.c2p.mes.module.mes.controller.admin.stocktransaction.vo.StockTransactionRespVO;
import cn.c2p.mes.module.mes.controller.app.stock.vo.AppStockInboundReqVO;
import cn.c2p.mes.module.mes.controller.app.stock.vo.AppStockOutboundReqVO;
import cn.c2p.mes.module.mes.controller.app.stock.vo.AppStockProductRespVO;

import java.util.List;

/**
 * 小程序 / App 库存只读查询
 */
public interface StockAppService {

    PageResult<AppStockProductRespVO> getProductStockPage(ProductPageReqVO pageReqVO);

    AppStockProductRespVO getProductByCode(String code);

    PageResult<StockTransactionRespVO> getStockTransactionPage(StockTransactionPageReqVO pageReqVO);

    /**
     * 小程序选品：关键字搜索产品与库存
     */
    List<AppStockProductRespVO> searchProductStockByKeyword(String keyword, Integer limit);

    Long createInboundFromApp(AppStockInboundReqVO reqVO, Long loginUserId);

    Long createOutboundFromApp(AppStockOutboundReqVO reqVO, Long loginUserId);

}
