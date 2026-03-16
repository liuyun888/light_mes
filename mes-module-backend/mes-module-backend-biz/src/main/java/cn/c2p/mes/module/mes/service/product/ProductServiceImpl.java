package cn.c2p.mes.module.mes.service.product;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import java.math.BigDecimal;
import java.util.Map;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import cn.c2p.mes.module.mes.controller.admin.product.vo.ProductPageReqVO;
import cn.c2p.mes.module.mes.controller.admin.product.vo.ProductRespVO;
import cn.c2p.mes.module.mes.controller.admin.product.vo.ProductSaveReqVO;
import cn.c2p.mes.module.mes.dal.dataobject.product.ProductDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.mes.dal.mysql.product.ProductMapper;
import cn.c2p.mes.module.mes.dal.mysql.unit.UnitMapper;
import cn.c2p.mes.module.mes.dal.mysql.route.RouteMapper;
import cn.c2p.mes.module.mes.dal.dataobject.unit.UnitDO;
import cn.c2p.mes.module.mes.dal.dataobject.route.RouteDO;
import com.alibaba.fastjson2.JSON;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 产品定义 Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class ProductServiceImpl implements ProductService {

    @Resource
    private ProductMapper productMapper;

    @Resource
    private UnitMapper unitMapper;

    @Resource
    private RouteMapper routeMapper;

    @Override
    public Long createProduct(ProductSaveReqVO createReqVO) {
        // 1. 编号唯一性校验
        validateProductCodeUnique(null, createReqVO.getCode());
        // 2. 关联单位、默认工艺路线存在性校验
        validateUnitExistsIfPresent(createReqVO.getUnitId());
        validateRouteExistsIfPresent(createReqVO.getDefaultRouteId());
        // 3. 组装 DO
        ProductDO product = BeanUtils.toBean(createReqVO, ProductDO.class);
        // 自定义字段 Map -> JSON 字符串
        Map<String, Object> customFields = createReqVO.getCustomFields();
        if (customFields != null && !customFields.isEmpty()) {
            product.setCustomFields(JSON.toJSONString(customFields));
        } else {
            product.setCustomFields(null);
        }
        // 初始化库存为 0
        product.setStockQty(BigDecimal.ZERO);
        // 4. 插入
        productMapper.insert(product);
        // 返回
        return product.getId();
    }

    @Override
    public void updateProduct(ProductSaveReqVO updateReqVO) {
        // 校验存在
        ProductDO dbProduct = validateProductExists(updateReqVO.getId());
        // 编号禁止修改
        if (updateReqVO.getCode() != null && !updateReqVO.getCode().equals(dbProduct.getCode())) {
            throw exception(PRODUCT_CODE_NOT_ALLOW_UPDATE);
        }
        // 关联单位、默认工艺路线存在性校验
        validateUnitExistsIfPresent(updateReqVO.getUnitId());
        validateRouteExistsIfPresent(updateReqVO.getDefaultRouteId());

        // 只更新允许修改的字段（排除 code、stockQty）
        ProductDO updateObj = new ProductDO();
        updateObj.setId(dbProduct.getId());
        updateObj.setName(updateReqVO.getName());
        updateObj.setSpec(updateReqVO.getSpec());
        updateObj.setUnitId(updateReqVO.getUnitId());
        updateObj.setDefaultRouteId(updateReqVO.getDefaultRouteId());
        updateObj.setStockWarnQty(updateReqVO.getStockWarnQty());
        Map<String, Object> customFields = updateReqVO.getCustomFields();
        if (customFields != null && !customFields.isEmpty()) {
            updateObj.setCustomFields(JSON.toJSONString(customFields));
        } else {
            updateObj.setCustomFields(null);
        }
        updateObj.setRemark(updateReqVO.getRemark());
        productMapper.updateById(updateObj);
    }

    @Override
    public void deleteProduct(Long id) {
        // 校验存在
        validateProductExists(id);
        // 工单引用检查
        Long count = productMapper.selectWorkOrderCountByProductId(id);
        if (count != null && count > 0) {
            throw exception(PRODUCT_IN_USE);
        }
        // 逻辑删除
        productMapper.deleteById(id);
    }

    private ProductDO validateProductExists(Long id) {
        ProductDO product = productMapper.selectById(id);
        if (product == null) {
            throw exception(PRODUCT_NOT_EXISTS);
        }
        return product;
    }

    private void validateProductCodeUnique(Long id, String code) {
        if (code == null) {
            return;
        }
        ProductDO exist = productMapper.selectByCode(code);
        if (exist != null && (id == null || !exist.getId().equals(id))) {
            throw exception(PRODUCT_CODE_DUPLICATE);
        }
    }

    private void validateUnitExistsIfPresent(Long unitId) {
        if (unitId == null) {
            return;
        }
        UnitDO unit = unitMapper.selectById(unitId);
        if (unit == null) {
            throw exception(UNIT_NOT_EXISTS);
        }
    }

    private void validateRouteExistsIfPresent(Long routeId) {
        if (routeId == null) {
            return;
        }
        RouteDO route = routeMapper.selectById(routeId);
        if (route == null) {
            throw exception(ROUTE_NOT_EXISTS);
        }
    }

    @Override
    public ProductDO getProduct(Long id) {
        return productMapper.selectById(id);
    }

    @Override
    public PageResult<ProductRespVO> getProductPage(ProductPageReqVO pageReqVO) {
        PageResult<ProductDO> page = productMapper.selectPage(pageReqVO);
        List<ProductDO> list = page.getList();
        if (list.isEmpty()) {
            return PageResult.empty(page.getTotal());
        }
        // 批量查询单位、工艺路线名称
        Set<Long> unitIds = list.stream()
                .map(ProductDO::getUnitId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        Set<Long> routeIds = list.stream()
                .map(ProductDO::getDefaultRouteId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        Map<Long, String> unitNameMap = unitIds.isEmpty() ? Map.of()
                : unitMapper.selectBatchIds(unitIds).stream()
                .collect(Collectors.toMap(UnitDO::getId, UnitDO::getName));
        Map<Long, String> routeNameMap = routeIds.isEmpty() ? Map.of()
                : routeMapper.selectBatchIds(routeIds).stream()
                .collect(Collectors.toMap(RouteDO::getId, RouteDO::getName));

        List<ProductRespVO> voList = BeanUtils.toBean(list, ProductRespVO.class);
        voList.forEach(vo -> {
            if (vo.getUnitId() != null) {
                vo.setUnitName(unitNameMap.get(vo.getUnitId()));
            }
            if (vo.getDefaultRouteId() != null) {
                vo.setDefaultRouteName(routeNameMap.get(vo.getDefaultRouteId()));
            }
        });
        return new PageResult<>(voList, page.getTotal());
    }

}