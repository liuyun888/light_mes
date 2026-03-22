package cn.c2p.mes.module.mes.service.stock;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.module.mes.controller.admin.inboundorder.vo.InboundOrderSaveReqVO;
import cn.c2p.mes.module.mes.controller.admin.outboundorder.vo.OutboundOrderSaveReqVO;
import cn.c2p.mes.module.mes.controller.admin.product.vo.ProductPageReqVO;
import cn.c2p.mes.module.mes.controller.admin.stocktransaction.vo.StockTransactionPageReqVO;
import cn.c2p.mes.module.mes.controller.admin.stocktransaction.vo.StockTransactionRespVO;
import cn.c2p.mes.module.mes.controller.app.stock.vo.AppStockInboundReqVO;
import cn.c2p.mes.module.mes.controller.app.stock.vo.AppStockOutboundReqVO;
import cn.c2p.mes.module.mes.controller.app.stock.vo.AppStockProductRespVO;
import cn.c2p.mes.module.mes.dal.dataobject.product.ProductDO;
import cn.c2p.mes.module.mes.dal.dataobject.stocktransaction.StockTransactionDO;
import cn.c2p.mes.module.mes.dal.mysql.product.ProductMapper;
import cn.c2p.mes.module.mes.dal.mysql.stocktransaction.StockTransactionMapper;
import cn.c2p.mes.module.mes.service.inboundorder.InboundOrderService;
import cn.c2p.mes.module.mes.service.outboundorder.OutboundOrderService;
import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.PRODUCT_NOT_EXISTS;

@Service
@Validated
public class StockAppServiceImpl implements StockAppService {

    @Resource
    private ProductMapper productMapper;
    @Resource
    private StockTransactionMapper stockTransactionMapper;
    @Resource
    private InboundOrderService inboundOrderService;
    @Resource
    private OutboundOrderService outboundOrderService;

    @Override
    public PageResult<AppStockProductRespVO> getProductStockPage(ProductPageReqVO pageReqVO) {
        PageResult<ProductDO> page = productMapper.selectPage(pageReqVO);
        return new PageResult<>(BeanUtils.toBean(page.getList(), AppStockProductRespVO.class), page.getTotal());
    }

    @Override
    public AppStockProductRespVO getProductByCode(String code) {
        ProductDO p = productMapper.selectByCode(code);
        if (p == null) {
            throw exception(PRODUCT_NOT_EXISTS);
        }
        return BeanUtils.toBean(p, AppStockProductRespVO.class);
    }

    @Override
    public PageResult<StockTransactionRespVO> getStockTransactionPage(StockTransactionPageReqVO pageReqVO) {
        PageResult<StockTransactionDO> page = stockTransactionMapper.selectPage(pageReqVO);
        return new PageResult<>(BeanUtils.toBean(page.getList(), StockTransactionRespVO.class), page.getTotal());
    }

    @Override
    public List<AppStockProductRespVO> searchProductStockByKeyword(String keyword, Integer limit) {
        List<ProductDO> list = productMapper.selectListByKeywordForStock(keyword, limit != null ? limit : 20);
        return BeanUtils.toBean(list, AppStockProductRespVO.class);
    }

    @Override
    public Long createInboundFromApp(AppStockInboundReqVO reqVO, Long loginUserId) {
        InboundOrderSaveReqVO save = new InboundOrderSaveReqVO();
        save.setInboundNo("APP-IN-" + System.currentTimeMillis() + "-" + (loginUserId != null ? loginUserId : 0));
        save.setInboundType(reqVO.getType());
        String remark = StrUtil.nullToDefault(reqVO.getRemark(), "");
        if (reqVO.getInTime() != null) {
            remark = remark + " [入库时间:" + reqVO.getInTime() + "]";
        }
        save.setRemark(StrUtil.blankToDefault(remark.trim(), null));
        List<InboundOrderSaveReqVO.InboundItemLineReqVO> lines = new ArrayList<>();
        for (AppStockInboundReqVO.Line line : reqVO.getItems()) {
            InboundOrderSaveReqVO.InboundItemLineReqVO l = new InboundOrderSaveReqVO.InboundItemLineReqVO();
            l.setProductId(line.getProductId());
            l.setQty(line.getQty());
            l.setRemark(line.getRemark());
            lines.add(l);
        }
        save.setItems(lines);
        return inboundOrderService.createInboundOrder(save);
    }

    @Override
    public Long createOutboundFromApp(AppStockOutboundReqVO reqVO, Long loginUserId) {
        OutboundOrderSaveReqVO save = new OutboundOrderSaveReqVO();
        save.setOutboundNo("APP-OUT-" + System.currentTimeMillis() + "-" + (loginUserId != null ? loginUserId : 0));
        save.setOutboundType(reqVO.getType());
        String remark = StrUtil.nullToDefault(reqVO.getRemark(), "");
        if (reqVO.getOutTime() != null) {
            remark = remark + " [出库时间:" + reqVO.getOutTime() + "]";
        }
        save.setRemark(StrUtil.blankToDefault(remark.trim(), null));
        List<OutboundOrderSaveReqVO.OutboundItemLineReqVO> lines = new ArrayList<>();
        for (AppStockOutboundReqVO.Line line : reqVO.getItems()) {
            OutboundOrderSaveReqVO.OutboundItemLineReqVO l = new OutboundOrderSaveReqVO.OutboundItemLineReqVO();
            l.setProductId(line.getProductId());
            l.setQty(line.getQty());
            l.setRemark(line.getRemark());
            lines.add(l);
        }
        save.setItems(lines);
        return outboundOrderService.createOutboundOrder(save);
    }

}
