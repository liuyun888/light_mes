package cn.c2p.mes.module.mes.service.stocktransaction;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.mes.controller.admin.stocktransaction.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.stocktransaction.StockTransactionDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 库存收发明细流水 Service 接口
 *
 * @author QQ
 */
public interface StockTransactionService {

    /**
     * 创建库存收发明细流水
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createStockTransaction(@Valid StockTransactionSaveReqVO createReqVO);

    /**
     * 更新库存收发明细流水
     *
     * @param updateReqVO 更新信息
     */
    void updateStockTransaction(@Valid StockTransactionSaveReqVO updateReqVO);

    /**
     * 删除库存收发明细流水
     *
     * @param id 编号
     */
    void deleteStockTransaction(Long id);

    /**
     * 获得库存收发明细流水
     *
     * @param id 编号
     * @return 库存收发明细流水
     */
    StockTransactionDO getStockTransaction(Long id);

    /**
     * 获得库存收发明细流水分页
     *
     * @param pageReqVO 分页查询
     * @return 库存收发明细流水分页
     */
    PageResult<StockTransactionDO> getStockTransactionPage(StockTransactionPageReqVO pageReqVO);

}