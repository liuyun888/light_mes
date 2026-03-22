package cn.c2p.mes.module.mes.service.stock;

import java.math.BigDecimal;

/**
 * 库存变动：更新产品库存并写入 mes_stock_transaction
 */
public interface StockInventoryService {

    /**
     * 入库一行（数量为正）
     */
    void applyInboundLine(Long productId, BigDecimal qty, Long bizId, String bizNo, String remark);

    /**
     * 出库一行（传入正数数量，内部记负流水并扣减库存）
     */
    void applyOutboundLine(Long productId, BigDecimal qty, Long bizId, String bizNo, String remark);

}
