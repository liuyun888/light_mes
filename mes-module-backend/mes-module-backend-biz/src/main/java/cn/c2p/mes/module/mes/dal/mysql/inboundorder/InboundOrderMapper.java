package cn.c2p.mes.module.mes.dal.mysql.inboundorder;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.inboundorder.InboundOrderDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.mes.controller.admin.inboundorder.vo.*;

/**
 * 入库单 Mapper
 *
 * @author QQ
 */
@Mapper
public interface InboundOrderMapper extends BaseMapperX<InboundOrderDO> {

    default InboundOrderDO selectByInboundNo(String inboundNo) {
        return selectOne(InboundOrderDO::getInboundNo, inboundNo);
    }

    default PageResult<InboundOrderDO> selectPage(InboundOrderPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<InboundOrderDO>()
                .eqIfPresent(InboundOrderDO::getInboundNo, reqVO.getInboundNo())
                .eqIfPresent(InboundOrderDO::getInboundType, reqVO.getInboundType())
                .eqIfPresent(InboundOrderDO::getWorkOrderId, reqVO.getWorkOrderId())
                .eqIfPresent(InboundOrderDO::getWorkOrderNo, reqVO.getWorkOrderNo())
                .eqIfPresent(InboundOrderDO::getStatus, reqVO.getStatus())
                .eqIfPresent(InboundOrderDO::getTotalQty, reqVO.getTotalQty())
                .eqIfPresent(InboundOrderDO::getApproveUserId, reqVO.getApproveUserId())
                .betweenIfPresent(InboundOrderDO::getApproveTime, reqVO.getApproveTime())
                .eqIfPresent(InboundOrderDO::getApproveRemark, reqVO.getApproveRemark())
                .eqIfPresent(InboundOrderDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(InboundOrderDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(InboundOrderDO::getId));
    }

}