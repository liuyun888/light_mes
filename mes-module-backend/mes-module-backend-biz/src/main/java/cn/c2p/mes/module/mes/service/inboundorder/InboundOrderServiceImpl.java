package cn.c2p.mes.module.mes.service.inboundorder;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.framework.security.core.util.SecurityFrameworkUtils;
import cn.c2p.mes.module.mes.controller.admin.inbounditem.vo.InboundItemRespVO;
import cn.c2p.mes.module.mes.controller.admin.inboundorder.vo.InboundOrderDetailRespVO;
import cn.c2p.mes.module.mes.controller.admin.inboundorder.vo.InboundOrderPageReqVO;
import cn.c2p.mes.module.mes.controller.admin.inboundorder.vo.InboundOrderSaveReqVO;
import cn.c2p.mes.module.mes.dal.dataobject.inbounditem.InboundItemDO;
import cn.c2p.mes.module.mes.dal.dataobject.inboundorder.InboundOrderDO;
import cn.c2p.mes.module.mes.dal.dataobject.product.ProductDO;
import cn.c2p.mes.module.mes.dal.dataobject.unit.UnitDO;
import cn.c2p.mes.module.mes.dal.mysql.inbounditem.InboundItemMapper;
import cn.c2p.mes.module.mes.dal.mysql.inboundorder.InboundOrderMapper;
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
 * 入库单 Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class InboundOrderServiceImpl implements InboundOrderService {

    public static final int STATUS_PENDING = 0;
    public static final int STATUS_APPROVED = 1;
    public static final int STATUS_REJECTED = 2;

    @Resource
    private InboundOrderMapper inboundOrderMapper;
    @Resource
    private InboundItemMapper inboundItemMapper;
    @Resource
    private ProductMapper productMapper;
    @Resource
    private UnitMapper unitMapper;
    @Resource
    private StockInventoryService stockInventoryService;

    private void validateItemQtys(List<InboundOrderSaveReqVO.InboundItemLineReqVO> items) {
        for (InboundOrderSaveReqVO.InboundItemLineReqVO line : items) {
            if (line.getQty() == null || line.getQty().compareTo(BigDecimal.ZERO) <= 0) {
                throw exception(STOCK_ORDER_ITEM_QTY_INVALID);
            }
        }
    }

    private BigDecimal sumQty(List<InboundOrderSaveReqVO.InboundItemLineReqVO> items) {
        BigDecimal s = BigDecimal.ZERO;
        for (InboundOrderSaveReqVO.InboundItemLineReqVO line : items) {
            s = s.add(line.getQty());
        }
        return s;
    }

    private InboundItemDO toInboundItemDO(InboundOrderSaveReqVO.InboundItemLineReqVO line, Long orderId) {
        ProductDO p = productMapper.selectById(line.getProductId());
        if (p == null) {
            throw exception(PRODUCT_NOT_EXISTS);
        }
        UnitDO unit = null;
        if (p.getUnitId() != null) {
            unit = unitMapper.selectById(p.getUnitId());
        }
        return InboundItemDO.builder()
                .inboundOrderId(orderId)
                .productId(p.getId())
                .productName(p.getName())
                .productCode(p.getCode())
                .qty(line.getQty())
                .unitId(p.getUnitId())
                .unitName(unit != null ? unit.getName() : null)
                .remark(line.getRemark())
                .build();
    }

    private void insertItems(Long orderId, List<InboundOrderSaveReqVO.InboundItemLineReqVO> items) {
        for (InboundOrderSaveReqVO.InboundItemLineReqVO line : items) {
            inboundItemMapper.insert(toInboundItemDO(line, orderId));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createInboundOrder(InboundOrderSaveReqVO createReqVO) {
        validateItemQtys(createReqVO.getItems());
        if (inboundOrderMapper.selectByInboundNo(createReqVO.getInboundNo()) != null) {
            throw exception(INBOUND_ORDER_NO_DUPLICATE);
        }
        InboundOrderDO order = BeanUtils.toBean(createReqVO, InboundOrderDO.class);
        order.setStatus(STATUS_PENDING);
        order.setTotalQty(sumQty(createReqVO.getItems()));
        order.setApproveUserId(null);
        order.setApproveTime(null);
        order.setApproveRemark(null);
        inboundOrderMapper.insert(order);
        insertItems(order.getId(), createReqVO.getItems());
        return order.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateInboundOrder(InboundOrderSaveReqVO updateReqVO) {
        if (updateReqVO.getId() == null) {
            throw exception(INBOUND_ORDER_NOT_EXISTS);
        }
        InboundOrderDO existing = inboundOrderMapper.selectById(updateReqVO.getId());
        if (existing == null) {
            throw exception(INBOUND_ORDER_NOT_EXISTS);
        }
        if (Objects.equals(existing.getStatus(), STATUS_APPROVED)) {
            throw exception(STOCK_ORDER_STATUS_ERROR);
        }
        validateItemQtys(updateReqVO.getItems());
        InboundOrderDO dup = inboundOrderMapper.selectByInboundNo(updateReqVO.getInboundNo());
        if (dup != null && !dup.getId().equals(updateReqVO.getId())) {
            throw exception(INBOUND_ORDER_NO_DUPLICATE);
        }

        InboundOrderDO updateObj = BeanUtils.toBean(updateReqVO, InboundOrderDO.class);
        updateObj.setStatus(Objects.equals(existing.getStatus(), STATUS_REJECTED) ? STATUS_PENDING : existing.getStatus());
        updateObj.setTotalQty(sumQty(updateReqVO.getItems()));
        if (Objects.equals(updateObj.getStatus(), STATUS_PENDING)) {
            updateObj.setApproveUserId(null);
            updateObj.setApproveTime(null);
            updateObj.setApproveRemark(null);
        }
        inboundOrderMapper.updateById(updateObj);

        inboundItemMapper.deleteByInboundOrderId(updateReqVO.getId());
        insertItems(updateReqVO.getId(), updateReqVO.getItems());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteInboundOrder(Long id) {
        InboundOrderDO existing = inboundOrderMapper.selectById(id);
        if (existing == null) {
            throw exception(INBOUND_ORDER_NOT_EXISTS);
        }
        if (Objects.equals(existing.getStatus(), STATUS_APPROVED)) {
            throw exception(STOCK_ORDER_STATUS_ERROR);
        }
        inboundItemMapper.deleteByInboundOrderId(id);
        inboundOrderMapper.deleteById(id);
    }

    private void validateInboundOrderExists(Long id) {
        if (inboundOrderMapper.selectById(id) == null) {
            throw exception(INBOUND_ORDER_NOT_EXISTS);
        }
    }

    @Override
    public InboundOrderDO getInboundOrder(Long id) {
        validateInboundOrderExists(id);
        return inboundOrderMapper.selectById(id);
    }

    @Override
    public InboundOrderDetailRespVO getInboundOrderDetail(Long id) {
        InboundOrderDO order = inboundOrderMapper.selectById(id);
        if (order == null) {
            throw exception(INBOUND_ORDER_NOT_EXISTS);
        }
        InboundOrderDetailRespVO vo = BeanUtils.toBean(order, InboundOrderDetailRespVO.class);
        vo.setItems(BeanUtils.toBean(inboundItemMapper.selectListByInboundOrderId(id), InboundItemRespVO.class));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveInboundOrder(Long id, String approveRemark) {
        InboundOrderDO order = inboundOrderMapper.selectById(id);
        if (order == null) {
            throw exception(INBOUND_ORDER_NOT_EXISTS);
        }
        if (!Objects.equals(order.getStatus(), STATUS_PENDING)) {
            throw exception(STOCK_ORDER_STATUS_ERROR);
        }
        List<InboundItemDO> items = inboundItemMapper.selectListByInboundOrderId(id);
        if (items == null || items.isEmpty()) {
            throw exception(STOCK_ORDER_ITEMS_EMPTY);
        }
        for (InboundItemDO it : items) {
            stockInventoryService.applyInboundLine(it.getProductId(), it.getQty(), id, order.getInboundNo(), it.getRemark());
        }
        InboundOrderDO up = new InboundOrderDO();
        up.setId(id);
        up.setStatus(STATUS_APPROVED);
        up.setApproveUserId(SecurityFrameworkUtils.getLoginUserId());
        up.setApproveTime(LocalDateTime.now());
        up.setApproveRemark(approveRemark);
        inboundOrderMapper.updateById(up);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectInboundOrder(Long id, String approveRemark) {
        InboundOrderDO order = inboundOrderMapper.selectById(id);
        if (order == null) {
            throw exception(INBOUND_ORDER_NOT_EXISTS);
        }
        if (!Objects.equals(order.getStatus(), STATUS_PENDING)) {
            throw exception(STOCK_ORDER_STATUS_ERROR);
        }
        InboundOrderDO up = new InboundOrderDO();
        up.setId(id);
        up.setStatus(STATUS_REJECTED);
        up.setApproveUserId(SecurityFrameworkUtils.getLoginUserId());
        up.setApproveTime(LocalDateTime.now());
        up.setApproveRemark(approveRemark);
        inboundOrderMapper.updateById(up);
    }

    @Override
    public PageResult<InboundOrderDO> getInboundOrderPage(InboundOrderPageReqVO pageReqVO) {
        return inboundOrderMapper.selectPage(pageReqVO);
    }

}
