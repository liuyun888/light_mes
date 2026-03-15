package cn.c2p.mes.module.mes.service.outbounditem;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.c2p.mes.module.mes.controller.admin.outbounditem.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.outbounditem.OutboundItemDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.mes.dal.mysql.outbounditem.OutboundItemMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 出库单明细 Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class OutboundItemServiceImpl implements OutboundItemService {

    @Resource
    private OutboundItemMapper outboundItemMapper;

    @Override
    public Long createOutboundItem(OutboundItemSaveReqVO createReqVO) {
        // 插入
        OutboundItemDO outboundItem = BeanUtils.toBean(createReqVO, OutboundItemDO.class);
        outboundItemMapper.insert(outboundItem);
        // 返回
        return outboundItem.getId();
    }

    @Override
    public void updateOutboundItem(OutboundItemSaveReqVO updateReqVO) {
        // 校验存在
        validateOutboundItemExists(updateReqVO.getId());
        // 更新
        OutboundItemDO updateObj = BeanUtils.toBean(updateReqVO, OutboundItemDO.class);
        outboundItemMapper.updateById(updateObj);
    }

    @Override
    public void deleteOutboundItem(Long id) {
        // 校验存在
        validateOutboundItemExists(id);
        // 删除
        outboundItemMapper.deleteById(id);
    }

    private void validateOutboundItemExists(Long id) {
        if (outboundItemMapper.selectById(id) == null) {
            throw exception(OUTBOUND_ITEM_NOT_EXISTS);
        }
    }

    @Override
    public OutboundItemDO getOutboundItem(Long id) {
        return outboundItemMapper.selectById(id);
    }

    @Override
    public PageResult<OutboundItemDO> getOutboundItemPage(OutboundItemPageReqVO pageReqVO) {
        return outboundItemMapper.selectPage(pageReqVO);
    }

}