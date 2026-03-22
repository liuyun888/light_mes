package cn.c2p.mes.module.mes.service.outboundorder;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.framework.security.core.util.SecurityFrameworkUtils;
import cn.c2p.mes.module.mes.controller.admin.outbounditem.vo.OutboundItemRespVO;
import cn.c2p.mes.module.mes.controller.admin.outboundorder.vo.OutboundOrderDetailRespVO;
import cn.c2p.mes.module.mes.controller.admin.outboundorder.vo.OutboundOrderPageReqVO;
import cn.c2p.mes.module.mes.controller.admin.outboundorder.vo.OutboundOrderSaveReqVO;
import cn.c2p.mes.module.mes.dal.dataobject.outbounditem.OutboundItemDO;
import cn.c2p.mes.module.mes.dal.dataobject.outboundorder.OutboundOrderDO;
import cn.c2p.mes.module.mes.dal.dataobject.product.ProductDO;
import cn.c2p.mes.module.mes.dal.dataobject.unit.UnitDO;
import cn.c2p.mes.module.mes.dal.mysql.outbounditem.OutboundItemMapper;
import cn.c2p.mes.module.mes.dal.mysql.outboundorder.OutboundOrderMapper;
import cn.c2p.mes.module.mes.dal.mysql.product.ProductMapper;
import cn.c2p.mes.module.mes.dal.mysql.unit.UnitMapper;
import cn.c2p.mes.module.mes.service.stock.StockInventoryService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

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

    public static final int STATUS_PENDING = 0;
    public static final int STATUS_APPROVED = 1;
    public static final int STATUS_REJECTED = 2;

    @Resource
    private OutboundOrderMapper outboundOrderMapper;
    @Resource
    private OutboundItemMapper outboundItemMapper;
    @Resource
    private ProductMapper productMapper;
    @Resource
    private UnitMapper unitMapper;
    @Resource
    private StockInventoryService stockInventoryService;

    private void validateItemQtys(List<OutboundOrderSaveReqVO.OutboundItemLineReqVO> items) {
        for (OutboundOrderSaveReqVO.OutboundItemLineReqVO line : items) {
            if (line.getQty() == null || line.getQty().compareTo(BigDecimal.ZERO) <= 0) {
                throw exception(STOCK_ORDER_ITEM_QTY_INVALID);
            }
        }
    }

    private BigDecimal sumQty(List<OutboundOrderSaveReqVO.OutboundItemLineReqVO> items) {
        BigDecimal s = BigDecimal.ZERO;
        for (OutboundOrderSaveReqVO.OutboundItemLineReqVO line : items) {
            s = s.add(line.getQty());
        }
        return s;
    }

    private OutboundItemDO toOutboundItemDO(OutboundOrderSaveReqVO.OutboundItemLineReqVO line, Long orderId) {
        ProductDO p = productMapper.selectById(line.getProductId());
        if (p == null) {
            throw exception(PRODUCT_NOT_EXISTS);
        }
        UnitDO unit = null;
        if (p.getUnitId() != null) {
            unit = unitMapper.selectById(p.getUnitId());
        }
        return OutboundItemDO.builder()
                .outboundOrderId(orderId)
                .productId(p.getId())
                .productName(p.getName())
                .productCode(p.getCode())
                .qty(line.getQty())
                .unitId(p.getUnitId())
                .unitName(unit != null ? unit.getName() : null)
                .remark(line.getRemark())
                .build();
    }

    private void insertItems(Long orderId, List<OutboundOrderSaveReqVO.OutboundItemLineReqVO> items) {
        for (OutboundOrderSaveReqVO.OutboundItemLineReqVO line : items) {
            outboundItemMapper.insert(toOutboundItemDO(line, orderId));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOutboundOrder(OutboundOrderSaveReqVO createReqVO) {
        validateItemQtys(createReqVO.getItems());
        if (outboundOrderMapper.selectByOutboundNo(createReqVO.getOutboundNo()) != null) {
            throw exception(OUTBOUND_ORDER_NO_DUPLICATE);
        }
        OutboundOrderDO order = BeanUtils.toBean(createReqVO, OutboundOrderDO.class);
        order.setStatus(STATUS_PENDING);
        order.setTotalQty(sumQty(createReqVO.getItems()));
        order.setApproveUserId(null);
        order.setApproveTime(null);
        order.setApproveRemark(null);
        outboundOrderMapper.insert(order);
        insertItems(order.getId(), createReqVO.getItems());
        return order.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOutboundOrder(OutboundOrderSaveReqVO updateReqVO) {
        if (updateReqVO.getId() == null) {
            throw exception(OUTBOUND_ORDER_NOT_EXISTS);
        }
        OutboundOrderDO existing = outboundOrderMapper.selectById(updateReqVO.getId());
        if (existing == null) {
            throw exception(OUTBOUND_ORDER_NOT_EXISTS);
        }
        if (Objects.equals(existing.getStatus(), STATUS_APPROVED)) {
            throw exception(STOCK_ORDER_STATUS_ERROR);
        }
        validateItemQtys(updateReqVO.getItems());
        OutboundOrderDO dup = outboundOrderMapper.selectByOutboundNo(updateReqVO.getOutboundNo());
        if (dup != null && !dup.getId().equals(updateReqVO.getId())) {
            throw exception(OUTBOUND_ORDER_NO_DUPLICATE);
        }

        OutboundOrderDO updateObj = BeanUtils.toBean(updateReqVO, OutboundOrderDO.class);
        updateObj.setStatus(Objects.equals(existing.getStatus(), STATUS_REJECTED) ? STATUS_PENDING : existing.getStatus());
        updateObj.setTotalQty(sumQty(updateReqVO.getItems()));
        if (Objects.equals(updateObj.getStatus(), STATUS_PENDING)) {
            updateObj.setApproveUserId(null);
            updateObj.setApproveTime(null);
            updateObj.setApproveRemark(null);
        }
        outboundOrderMapper.updateById(updateObj);

        outboundItemMapper.deleteByOutboundOrderId(updateReqVO.getId());
        insertItems(updateReqVO.getId(), updateReqVO.getItems());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOutboundOrder(Long id) {
        OutboundOrderDO existing = outboundOrderMapper.selectById(id);
        if (existing == null) {
            throw exception(OUTBOUND_ORDER_NOT_EXISTS);
        }
        if (Objects.equals(existing.getStatus(), STATUS_APPROVED)) {
            throw exception(STOCK_ORDER_STATUS_ERROR);
        }
        outboundItemMapper.deleteByOutboundOrderId(id);
        outboundOrderMapper.deleteById(id);
    }

    private void validateOutboundOrderExists(Long id) {
        if (outboundOrderMapper.selectById(id) == null) {
            throw exception(OUTBOUND_ORDER_NOT_EXISTS);
        }
    }

    @Override
    public OutboundOrderDO getOutboundOrder(Long id) {
        validateOutboundOrderExists(id);
        return outboundOrderMapper.selectById(id);
    }

    @Override
    public OutboundOrderDetailRespVO getOutboundOrderDetail(Long id) {
        OutboundOrderDO order = outboundOrderMapper.selectById(id);
        if (order == null) {
            throw exception(OUTBOUND_ORDER_NOT_EXISTS);
        }
        OutboundOrderDetailRespVO vo = BeanUtils.toBean(order, OutboundOrderDetailRespVO.class);
        vo.setItems(BeanUtils.toBean(outboundItemMapper.selectListByOutboundOrderId(id), OutboundItemRespVO.class));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveOutboundOrder(Long id, String approveRemark) {
        OutboundOrderDO order = outboundOrderMapper.selectById(id);
        if (order == null) {
            throw exception(OUTBOUND_ORDER_NOT_EXISTS);
        }
        if (!Objects.equals(order.getStatus(), STATUS_PENDING)) {
            throw exception(STOCK_ORDER_STATUS_ERROR);
        }
        List<OutboundItemDO> items = outboundItemMapper.selectListByOutboundOrderId(id);
        if (items == null || items.isEmpty()) {
            throw exception(STOCK_ORDER_ITEMS_EMPTY);
        }
        for (OutboundItemDO it : items) {
            stockInventoryService.applyOutboundLine(it.getProductId(), it.getQty(), id, order.getOutboundNo(), it.getRemark());
        }
        OutboundOrderDO up = new OutboundOrderDO();
        up.setId(id);
        up.setStatus(STATUS_APPROVED);
        up.setApproveUserId(SecurityFrameworkUtils.getLoginUserId());
        up.setApproveTime(LocalDateTime.now());
        up.setApproveRemark(approveRemark);
        outboundOrderMapper.updateById(up);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectOutboundOrder(Long id, String approveRemark) {
        OutboundOrderDO order = outboundOrderMapper.selectById(id);
        if (order == null) {
            throw exception(OUTBOUND_ORDER_NOT_EXISTS);
        }
        if (!Objects.equals(order.getStatus(), STATUS_PENDING)) {
            throw exception(STOCK_ORDER_STATUS_ERROR);
        }
        OutboundOrderDO up = new OutboundOrderDO();
        up.setId(id);
        up.setStatus(STATUS_REJECTED);
        up.setApproveUserId(SecurityFrameworkUtils.getLoginUserId());
        up.setApproveTime(LocalDateTime.now());
        up.setApproveRemark(approveRemark);
        outboundOrderMapper.updateById(up);
    }

    @Override
    public PageResult<OutboundOrderDO> getOutboundOrderPage(OutboundOrderPageReqVO pageReqVO) {
        return outboundOrderMapper.selectPage(pageReqVO);
    }

}
