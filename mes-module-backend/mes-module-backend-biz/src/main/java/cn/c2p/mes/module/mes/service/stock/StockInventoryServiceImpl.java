package cn.c2p.mes.module.mes.service.stock;

import cn.c2p.mes.module.mes.dal.dataobject.product.ProductDO;
import cn.c2p.mes.module.mes.dal.dataobject.stocktransaction.StockTransactionDO;
import cn.c2p.mes.module.mes.dal.mysql.product.ProductMapper;
import cn.c2p.mes.module.mes.dal.mysql.stocktransaction.StockTransactionMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

@Service
@Validated
public class StockInventoryServiceImpl implements StockInventoryService {

    @Resource
    private ProductMapper productMapper;
    @Resource
    private StockTransactionMapper stockTransactionMapper;

    private static BigDecimal nz(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    private void validatePositiveQty(BigDecimal qty) {
        if (qty == null || qty.compareTo(BigDecimal.ZERO) <= 0) {
            throw exception(STOCK_ORDER_ITEM_QTY_INVALID);
        }
    }

    @Override
    public void applyInboundLine(Long productId, BigDecimal qty, Long bizId, String bizNo, String remark) {
        validatePositiveQty(qty);
        ProductDO p = productMapper.selectById(productId);
        if (p == null) {
            throw exception(PRODUCT_NOT_EXISTS);
        }
        BigDecimal before = nz(p.getStockQty());
        int rows = productMapper.incrementStockQty(productId, qty);
        if (rows != 1) {
            throw exception(PRODUCT_NOT_EXISTS);
        }
        ProductDO afterP = productMapper.selectById(productId);
        BigDecimal after = nz(afterP != null ? afterP.getStockQty() : null);
        StockTransactionDO tx = StockTransactionDO.builder()
                .productId(productId)
                .productName(p.getName())
                .productCode(p.getCode())
                .bizType(1)
                .bizId(bizId)
                .bizNo(bizNo)
                .qty(qty)
                .beforeQty(before)
                .afterQty(after)
                .remark(remark)
                .build();
        stockTransactionMapper.insert(tx);
    }

    @Override
    public void applyOutboundLine(Long productId, BigDecimal qty, Long bizId, String bizNo, String remark) {
        validatePositiveQty(qty);
        ProductDO p = productMapper.selectById(productId);
        if (p == null) {
            throw exception(PRODUCT_NOT_EXISTS);
        }
        BigDecimal before = nz(p.getStockQty());
        BigDecimal delta = qty.negate();
        int rows = productMapper.incrementStockQty(productId, delta);
        if (rows != 1) {
            throw exception(STOCK_NOT_ENOUGH);
        }
        ProductDO afterP = productMapper.selectById(productId);
        BigDecimal after = nz(afterP != null ? afterP.getStockQty() : null);
        StockTransactionDO tx = StockTransactionDO.builder()
                .productId(productId)
                .productName(p.getName())
                .productCode(p.getCode())
                .bizType(2)
                .bizId(bizId)
                .bizNo(bizNo)
                .qty(delta)
                .beforeQty(before)
                .afterQty(after)
                .remark(remark)
                .build();
        stockTransactionMapper.insert(tx);
    }

}
