package cn.c2p.mes.module.mes.service.stocktransaction;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.c2p.mes.module.mes.controller.admin.stocktransaction.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.stocktransaction.StockTransactionDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.mes.dal.mysql.stocktransaction.StockTransactionMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 库存收发明细流水 Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class StockTransactionServiceImpl implements StockTransactionService {

    @Resource
    private StockTransactionMapper stockTransactionMapper;

    @Override
    public Long createStockTransaction(StockTransactionSaveReqVO createReqVO) {
        // 插入
        StockTransactionDO stockTransaction = BeanUtils.toBean(createReqVO, StockTransactionDO.class);
        stockTransactionMapper.insert(stockTransaction);
        // 返回
        return stockTransaction.getId();
    }

    @Override
    public void updateStockTransaction(StockTransactionSaveReqVO updateReqVO) {
        // 校验存在
        validateStockTransactionExists(updateReqVO.getId());
        // 更新
        StockTransactionDO updateObj = BeanUtils.toBean(updateReqVO, StockTransactionDO.class);
        stockTransactionMapper.updateById(updateObj);
    }

    @Override
    public void deleteStockTransaction(Long id) {
        // 校验存在
        validateStockTransactionExists(id);
        // 删除
        stockTransactionMapper.deleteById(id);
    }

    private void validateStockTransactionExists(Long id) {
        if (stockTransactionMapper.selectById(id) == null) {
            throw exception(STOCK_TRANSACTION_NOT_EXISTS);
        }
    }

    @Override
    public StockTransactionDO getStockTransaction(Long id) {
        return stockTransactionMapper.selectById(id);
    }

    @Override
    public PageResult<StockTransactionDO> getStockTransactionPage(StockTransactionPageReqVO pageReqVO) {
        return stockTransactionMapper.selectPage(pageReqVO);
    }

}