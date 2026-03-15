package cn.c2p.mes.module.mes.service.outbounditem;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.mes.controller.admin.outbounditem.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.outbounditem.OutboundItemDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 出库单明细 Service 接口
 *
 * @author QQ
 */
public interface OutboundItemService {

    /**
     * 创建出库单明细
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createOutboundItem(@Valid OutboundItemSaveReqVO createReqVO);

    /**
     * 更新出库单明细
     *
     * @param updateReqVO 更新信息
     */
    void updateOutboundItem(@Valid OutboundItemSaveReqVO updateReqVO);

    /**
     * 删除出库单明细
     *
     * @param id 编号
     */
    void deleteOutboundItem(Long id);

    /**
     * 获得出库单明细
     *
     * @param id 编号
     * @return 出库单明细
     */
    OutboundItemDO getOutboundItem(Long id);

    /**
     * 获得出库单明细分页
     *
     * @param pageReqVO 分页查询
     * @return 出库单明细分页
     */
    PageResult<OutboundItemDO> getOutboundItemPage(OutboundItemPageReqVO pageReqVO);

}