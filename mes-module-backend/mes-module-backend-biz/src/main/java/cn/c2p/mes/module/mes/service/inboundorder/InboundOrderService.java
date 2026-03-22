package cn.c2p.mes.module.mes.service.inboundorder;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.mes.controller.admin.inboundorder.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.inboundorder.InboundOrderDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 入库单 Service 接口
 *
 * @author QQ
 */
public interface InboundOrderService {

    /**
     * 创建入库单
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createInboundOrder(@Valid InboundOrderSaveReqVO createReqVO);

    /**
     * 更新入库单
     *
     * @param updateReqVO 更新信息
     */
    void updateInboundOrder(@Valid InboundOrderSaveReqVO updateReqVO);

    /**
     * 删除入库单
     *
     * @param id 编号
     */
    void deleteInboundOrder(Long id);

    /**
     * 获得入库单
     *
     * @param id 编号
     * @return 入库单
     */
    InboundOrderDO getInboundOrder(Long id);

    /**
     * 入库单详情（含明细）
     */
    InboundOrderDetailRespVO getInboundOrderDetail(Long id);

    /**
     * 审核通过（增加库存并记流水）
     */
    void approveInboundOrder(Long id, String approveRemark);

    /**
     * 驳回（不改库存）
     */
    void rejectInboundOrder(Long id, String approveRemark);

    /**
     * 获得入库单分页
     *
     * @param pageReqVO 分页查询
     * @return 入库单分页
     */
    PageResult<InboundOrderDO> getInboundOrderPage(InboundOrderPageReqVO pageReqVO);

}