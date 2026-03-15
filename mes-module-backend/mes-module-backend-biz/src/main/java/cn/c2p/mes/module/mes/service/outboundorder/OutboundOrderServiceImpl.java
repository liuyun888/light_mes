package cn.c2p.mes.module.mes.service.outboundorder;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.c2p.mes.module.mes.controller.admin.outboundorder.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.outboundorder.OutboundOrderDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.mes.dal.mysql.outboundorder.OutboundOrderMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 出库单 Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class OutboundOrderServiceImpl implements OutboundOrderService {

    @Resource
    private OutboundOrderMapper outboundOrderMapper;

    @Override
    public Long createOutboundOrder(OutboundOrderSaveReqVO createReqVO) {
        // 插入
        OutboundOrderDO outboundOrder = BeanUtils.toBean(createReqVO, OutboundOrderDO.class);
        outboundOrderMapper.insert(outboundOrder);
        // 返回
        return outboundOrder.getId();
    }

    @Override
    public void updateOutboundOrder(OutboundOrderSaveReqVO updateReqVO) {
        // 校验存在
        validateOutboundOrderExists(updateReqVO.getId());
        // 更新
        OutboundOrderDO updateObj = BeanUtils.toBean(updateReqVO, OutboundOrderDO.class);
        outboundOrderMapper.updateById(updateObj);
    }

    @Override
    public void deleteOutboundOrder(Long id) {
        // 校验存在
        validateOutboundOrderExists(id);
        // 删除
        outboundOrderMapper.deleteById(id);
    }

    private void validateOutboundOrderExists(Long id) {
        if (outboundOrderMapper.selectById(id) == null) {
            throw exception(OUTBOUND_ORDER_NOT_EXISTS);
        }
    }

    @Override
    public OutboundOrderDO getOutboundOrder(Long id) {
        return outboundOrderMapper.selectById(id);
    }

    @Override
    public PageResult<OutboundOrderDO> getOutboundOrderPage(OutboundOrderPageReqVO pageReqVO) {
        return outboundOrderMapper.selectPage(pageReqVO);
    }

}