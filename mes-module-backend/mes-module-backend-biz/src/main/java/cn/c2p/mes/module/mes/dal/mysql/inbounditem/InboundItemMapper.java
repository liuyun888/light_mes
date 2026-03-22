package cn.c2p.mes.module.mes.dal.mysql.inbounditem;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.inbounditem.InboundItemDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.mes.controller.admin.inbounditem.vo.*;

/**
 * 入库单明细 Mapper
 *
 * @author QQ
 */
@Mapper
public interface InboundItemMapper extends BaseMapperX<InboundItemDO> {

    default java.util.List<InboundItemDO> selectListByInboundOrderId(Long inboundOrderId) {
        return selectList(InboundItemDO::getInboundOrderId, inboundOrderId);
    }

    default void deleteByInboundOrderId(Long inboundOrderId) {
        delete(new LambdaQueryWrapperX<InboundItemDO>().eq(InboundItemDO::getInboundOrderId, inboundOrderId));
    }

    default PageResult<InboundItemDO> selectPage(InboundItemPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<InboundItemDO>()
                .eqIfPresent(InboundItemDO::getInboundOrderId, reqVO.getInboundOrderId())
                .eqIfPresent(InboundItemDO::getProductId, reqVO.getProductId())
                .likeIfPresent(InboundItemDO::getProductName, reqVO.getProductName())
                .eqIfPresent(InboundItemDO::getProductCode, reqVO.getProductCode())
                .eqIfPresent(InboundItemDO::getQty, reqVO.getQty())
                .eqIfPresent(InboundItemDO::getUnitId, reqVO.getUnitId())
                .likeIfPresent(InboundItemDO::getUnitName, reqVO.getUnitName())
                .eqIfPresent(InboundItemDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(InboundItemDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(InboundItemDO::getId));
    }

}