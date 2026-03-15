package cn.c2p.mes.module.mes.service.inboundorder;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.c2p.mes.module.mes.controller.admin.inboundorder.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.inboundorder.InboundOrderDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.mes.dal.mysql.inboundorder.InboundOrderMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 入库单 Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class InboundOrderServiceImpl implements InboundOrderService {

    @Resource
    private InboundOrderMapper inboundOrderMapper;

    @Override
    public Long createInboundOrder(InboundOrderSaveReqVO createReqVO) {
        // 插入
        InboundOrderDO inboundOrder = BeanUtils.toBean(createReqVO, InboundOrderDO.class);
        inboundOrderMapper.insert(inboundOrder);
        // 返回
        return inboundOrder.getId();
    }

    @Override
    public void updateInboundOrder(InboundOrderSaveReqVO updateReqVO) {
        // 校验存在
        validateInboundOrderExists(updateReqVO.getId());
        // 更新
        InboundOrderDO updateObj = BeanUtils.toBean(updateReqVO, InboundOrderDO.class);
        inboundOrderMapper.updateById(updateObj);
    }

    @Override
    public void deleteInboundOrder(Long id) {
        // 校验存在
        validateInboundOrderExists(id);
        // 删除
        inboundOrderMapper.deleteById(id);
    }

    private void validateInboundOrderExists(Long id) {
        if (inboundOrderMapper.selectById(id) == null) {
            throw exception(INBOUND_ORDER_NOT_EXISTS);
        }
    }

    @Override
    public InboundOrderDO getInboundOrder(Long id) {
        return inboundOrderMapper.selectById(id);
    }

    @Override
    public PageResult<InboundOrderDO> getInboundOrderPage(InboundOrderPageReqVO pageReqVO) {
        return inboundOrderMapper.selectPage(pageReqVO);
    }

}