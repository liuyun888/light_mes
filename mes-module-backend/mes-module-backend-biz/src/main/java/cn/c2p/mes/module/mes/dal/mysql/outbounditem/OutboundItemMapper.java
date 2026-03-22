package cn.c2p.mes.module.mes.dal.mysql.outbounditem;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.outbounditem.OutboundItemDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.mes.controller.admin.outbounditem.vo.*;

/**
 * 出库单明细 Mapper
 *
 * @author QQ
 */
@Mapper
public interface OutboundItemMapper extends BaseMapperX<OutboundItemDO> {

    default java.util.List<OutboundItemDO> selectListByOutboundOrderId(Long outboundOrderId) {
        return selectList(OutboundItemDO::getOutboundOrderId, outboundOrderId);
    }

    default void deleteByOutboundOrderId(Long outboundOrderId) {
        delete(new LambdaQueryWrapperX<OutboundItemDO>().eq(OutboundItemDO::getOutboundOrderId, outboundOrderId));
    }

    default PageResult<OutboundItemDO> selectPage(OutboundItemPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<OutboundItemDO>()
                .eqIfPresent(OutboundItemDO::getOutboundOrderId, reqVO.getOutboundOrderId())
                .eqIfPresent(OutboundItemDO::getProductId, reqVO.getProductId())
                .likeIfPresent(OutboundItemDO::getProductName, reqVO.getProductName())
                .eqIfPresent(OutboundItemDO::getProductCode, reqVO.getProductCode())
                .eqIfPresent(OutboundItemDO::getQty, reqVO.getQty())
                .eqIfPresent(OutboundItemDO::getUnitId, reqVO.getUnitId())
                .likeIfPresent(OutboundItemDO::getUnitName, reqVO.getUnitName())
                .eqIfPresent(OutboundItemDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(OutboundItemDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(OutboundItemDO::getId));
    }

}