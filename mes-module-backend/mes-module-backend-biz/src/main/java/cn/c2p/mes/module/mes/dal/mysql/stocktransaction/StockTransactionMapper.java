package cn.c2p.mes.module.mes.dal.mysql.stocktransaction;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.stocktransaction.StockTransactionDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.mes.controller.admin.stocktransaction.vo.*;

/**
 * 库存收发明细流水 Mapper
 *
 * @author QQ
 */
@Mapper
public interface StockTransactionMapper extends BaseMapperX<StockTransactionDO> {

    default PageResult<StockTransactionDO> selectPage(StockTransactionPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<StockTransactionDO>()
                .eqIfPresent(StockTransactionDO::getProductId, reqVO.getProductId())
                .likeIfPresent(StockTransactionDO::getProductName, reqVO.getProductName())
                .eqIfPresent(StockTransactionDO::getProductCode, reqVO.getProductCode())
                .eqIfPresent(StockTransactionDO::getBizType, reqVO.getBizType())
                .eqIfPresent(StockTransactionDO::getBizId, reqVO.getBizId())
                .eqIfPresent(StockTransactionDO::getBizNo, reqVO.getBizNo())
                .eqIfPresent(StockTransactionDO::getQty, reqVO.getQty())
                .eqIfPresent(StockTransactionDO::getBeforeQty, reqVO.getBeforeQty())
                .eqIfPresent(StockTransactionDO::getAfterQty, reqVO.getAfterQty())
                .eqIfPresent(StockTransactionDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(StockTransactionDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(StockTransactionDO::getId));
    }

}