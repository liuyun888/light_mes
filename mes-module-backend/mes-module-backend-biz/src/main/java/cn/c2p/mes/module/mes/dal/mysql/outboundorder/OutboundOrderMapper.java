package cn.c2p.mes.module.mes.dal.mysql.outboundorder;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.outboundorder.OutboundOrderDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.mes.controller.admin.outboundorder.vo.*;

/**
 * 出库单 Mapper
 *
 * @author QQ
 */
@Mapper
public interface OutboundOrderMapper extends BaseMapperX<OutboundOrderDO> {

    default OutboundOrderDO selectByOutboundNo(String outboundNo) {
        return selectOne(OutboundOrderDO::getOutboundNo, outboundNo);
    }

    default PageResult<OutboundOrderDO> selectPage(OutboundOrderPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<OutboundOrderDO>()
                .eqIfPresent(OutboundOrderDO::getOutboundNo, reqVO.getOutboundNo())
                .eqIfPresent(OutboundOrderDO::getOutboundType, reqVO.getOutboundType())
                .eqIfPresent(OutboundOrderDO::getWorkOrderId, reqVO.getWorkOrderId())
                .eqIfPresent(OutboundOrderDO::getWorkOrderNo, reqVO.getWorkOrderNo())
                .eqIfPresent(OutboundOrderDO::getStatus, reqVO.getStatus())
                .eqIfPresent(OutboundOrderDO::getTotalQty, reqVO.getTotalQty())
                .eqIfPresent(OutboundOrderDO::getApproveUserId, reqVO.getApproveUserId())
                .betweenIfPresent(OutboundOrderDO::getApproveTime, reqVO.getApproveTime())
                .eqIfPresent(OutboundOrderDO::getApproveRemark, reqVO.getApproveRemark())
                .eqIfPresent(OutboundOrderDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(OutboundOrderDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(OutboundOrderDO::getId));
    }

}