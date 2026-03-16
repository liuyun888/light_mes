package cn.c2p.mes.module.mes.dal.mysql.workorder;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.workorder.WorkOrderDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.mes.controller.admin.workorder.vo.*;

/**
 * 生产工单 Mapper
 *
 * @author QQ
 */
@Mapper
public interface WorkOrderMapper extends BaseMapperX<WorkOrderDO> {

    default WorkOrderDO selectByOrderNo(String orderNo) {
        return selectOne(new LambdaQueryWrapperX<WorkOrderDO>()
                .eq(WorkOrderDO::getOrderNo, orderNo)
                .last("LIMIT 1"));
    }

    default PageResult<WorkOrderDO> selectPage(WorkOrderPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<WorkOrderDO>()
                .eqIfPresent(WorkOrderDO::getOrderNo, reqVO.getOrderNo())
                .eqIfPresent(WorkOrderDO::getProductId, reqVO.getProductId())
                .likeIfPresent(WorkOrderDO::getProductName, reqVO.getProductName())
                .eqIfPresent(WorkOrderDO::getProductCode, reqVO.getProductCode())
                .eqIfPresent(WorkOrderDO::getRouteId, reqVO.getRouteId())
                .eqIfPresent(WorkOrderDO::getStatus, reqVO.getStatus())
                .eqIfPresent(WorkOrderDO::getPlanQty, reqVO.getPlanQty())
                .eqIfPresent(WorkOrderDO::getGoodQty, reqVO.getGoodQty())
                .eqIfPresent(WorkOrderDO::getDefectQty, reqVO.getDefectQty())
                .eqIfPresent(WorkOrderDO::getPlanStart, reqVO.getPlanStart())
                .betweenIfPresent(WorkOrderDO::getPlanEnd, reqVO.getPlanEnd())
                .eqIfPresent(WorkOrderDO::getActualStart, reqVO.getActualStart())
                .eqIfPresent(WorkOrderDO::getActualEnd, reqVO.getActualEnd())
                .eqIfPresent(WorkOrderDO::getQrCodeUrl, reqVO.getQrCodeUrl())
                .eqIfPresent(WorkOrderDO::getCustomFields, reqVO.getCustomFields())
                .eqIfPresent(WorkOrderDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(WorkOrderDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(WorkOrderDO::getId));
    }

}