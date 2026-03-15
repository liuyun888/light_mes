package cn.c2p.mes.module.mes.service.inbounditem;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.mes.controller.admin.inbounditem.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.inbounditem.InboundItemDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 入库单明细 Service 接口
 *
 * @author QQ
 */
public interface InboundItemService {

    /**
     * 创建入库单明细
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createInboundItem(@Valid InboundItemSaveReqVO createReqVO);

    /**
     * 更新入库单明细
     *
     * @param updateReqVO 更新信息
     */
    void updateInboundItem(@Valid InboundItemSaveReqVO updateReqVO);

    /**
     * 删除入库单明细
     *
     * @param id 编号
     */
    void deleteInboundItem(Long id);

    /**
     * 获得入库单明细
     *
     * @param id 编号
     * @return 入库单明细
     */
    InboundItemDO getInboundItem(Long id);

    /**
     * 获得入库单明细分页
     *
     * @param pageReqVO 分页查询
     * @return 入库单明细分页
     */
    PageResult<InboundItemDO> getInboundItemPage(InboundItemPageReqVO pageReqVO);

}