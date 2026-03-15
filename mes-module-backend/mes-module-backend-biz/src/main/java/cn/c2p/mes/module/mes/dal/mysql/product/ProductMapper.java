package cn.c2p.mes.module.mes.dal.mysql.product;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.product.ProductDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.mes.controller.admin.product.vo.*;

/**
 * 产品定义 Mapper
 *
 * @author QQ
 */
@Mapper
public interface ProductMapper extends BaseMapperX<ProductDO> {

    default PageResult<ProductDO> selectPage(ProductPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ProductDO>()
                .eqIfPresent(ProductDO::getCode, reqVO.getCode())
                .likeIfPresent(ProductDO::getName, reqVO.getName())
                .eqIfPresent(ProductDO::getSpec, reqVO.getSpec())
                .eqIfPresent(ProductDO::getUnitId, reqVO.getUnitId())
                .eqIfPresent(ProductDO::getDefaultRouteId, reqVO.getDefaultRouteId())
                .eqIfPresent(ProductDO::getStockQty, reqVO.getStockQty())
                .eqIfPresent(ProductDO::getStockWarnQty, reqVO.getStockWarnQty())
                .eqIfPresent(ProductDO::getCustomFields, reqVO.getCustomFields())
                .eqIfPresent(ProductDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(ProductDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ProductDO::getId));
    }

}