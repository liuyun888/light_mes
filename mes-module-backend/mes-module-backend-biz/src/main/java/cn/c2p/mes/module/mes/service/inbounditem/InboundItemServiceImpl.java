package cn.c2p.mes.module.mes.service.inbounditem;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.c2p.mes.module.mes.controller.admin.inbounditem.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.inbounditem.InboundItemDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.mes.dal.mysql.inbounditem.InboundItemMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 入库单明细 Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class InboundItemServiceImpl implements InboundItemService {

    @Resource
    private InboundItemMapper inboundItemMapper;

    @Override
    public Long createInboundItem(InboundItemSaveReqVO createReqVO) {
        // 插入
        InboundItemDO inboundItem = BeanUtils.toBean(createReqVO, InboundItemDO.class);
        inboundItemMapper.insert(inboundItem);
        // 返回
        return inboundItem.getId();
    }

    @Override
    public void updateInboundItem(InboundItemSaveReqVO updateReqVO) {
        // 校验存在
        validateInboundItemExists(updateReqVO.getId());
        // 更新
        InboundItemDO updateObj = BeanUtils.toBean(updateReqVO, InboundItemDO.class);
        inboundItemMapper.updateById(updateObj);
    }

    @Override
    public void deleteInboundItem(Long id) {
        // 校验存在
        validateInboundItemExists(id);
        // 删除
        inboundItemMapper.deleteById(id);
    }

    private void validateInboundItemExists(Long id) {
        if (inboundItemMapper.selectById(id) == null) {
            throw exception(INBOUND_ITEM_NOT_EXISTS);
        }
    }

    @Override
    public InboundItemDO getInboundItem(Long id) {
        return inboundItemMapper.selectById(id);
    }

    @Override
    public PageResult<InboundItemDO> getInboundItemPage(InboundItemPageReqVO pageReqVO) {
        return inboundItemMapper.selectPage(pageReqVO);
    }

}