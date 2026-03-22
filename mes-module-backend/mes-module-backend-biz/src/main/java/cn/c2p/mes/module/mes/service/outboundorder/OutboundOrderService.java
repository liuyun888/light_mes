package cn.c2p.mes.module.mes.service.outboundorder;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.mes.controller.admin.outboundorder.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.outboundorder.OutboundOrderDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 出库单 Service 接口
 *
 * @author QQ
 */
public interface OutboundOrderService {

    /**
     * 创建出库单
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createOutboundOrder(@Valid OutboundOrderSaveReqVO createReqVO);

    /**
     * 更新出库单
     *
     * @param updateReqVO 更新信息
     */
    void updateOutboundOrder(@Valid OutboundOrderSaveReqVO updateReqVO);

    /**
     * 删除出库单
     *
     * @param id 编号
     */
    void deleteOutboundOrder(Long id);

    /**
     * 获得出库单
     *
     * @param id 编号
     * @return 出库单
     */
    OutboundOrderDO getOutboundOrder(Long id);

    /**
     * 出库单详情（含明细）
     */
    OutboundOrderDetailRespVO getOutboundOrderDetail(Long id);

    /**
     * 审核通过（扣减库存并记流水）
     */
    void approveOutboundOrder(Long id, String approveRemark);

    /**
     * 驳回（不改库存）
     */
    void rejectOutboundOrder(Long id, String approveRemark);

    /**
     * 获得出库单分页
     *
     * @param pageReqVO 分页查询
     * @return 出库单分页
     */
    PageResult<OutboundOrderDO> getOutboundOrderPage(OutboundOrderPageReqVO pageReqVO);

}