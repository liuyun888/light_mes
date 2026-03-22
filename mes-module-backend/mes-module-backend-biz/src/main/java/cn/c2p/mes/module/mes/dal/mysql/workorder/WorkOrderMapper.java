package cn.c2p.mes.module.mes.dal.mysql.workorder;

import java.math.BigDecimal;
import java.util.List;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.workorder.WorkOrderDO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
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

    /**
     * 小程序：与当前用户相关的工单（分配任务中包含该用户）
     */
    default List<WorkOrderDO> selectMyRelatedWorkOrders(Long userId, Integer workOrderStatus) {
        LambdaQueryWrapper<WorkOrderDO> w = new LambdaQueryWrapperX<WorkOrderDO>()
                .eq(workOrderStatus != null, WorkOrderDO::getStatus, workOrderStatus)
                .apply("EXISTS (SELECT 1 FROM mes_task t WHERE t.deleted = 0 AND t.work_order_id = mes_work_order.id"
                        + " AND JSON_CONTAINS(COALESCE(t.assignee_ids, '[]'), JSON_ARRAY({0})))", userId)
                .orderByDesc(WorkOrderDO::getId);
        return selectList(w);
    }

    @Update("""
            UPDATE mes_work_order
            SET good_qty = IFNULL(good_qty, 0) + #{deltaGood},
                defect_qty = IFNULL(defect_qty, 0) + #{deltaDefect}
            WHERE id = #{workOrderId} AND deleted = 0
            """)
    void incrementGoodDefectQty(@Param("workOrderId") Long workOrderId,
                                @Param("deltaGood") BigDecimal deltaGood,
                                @Param("deltaDefect") BigDecimal deltaDefect);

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