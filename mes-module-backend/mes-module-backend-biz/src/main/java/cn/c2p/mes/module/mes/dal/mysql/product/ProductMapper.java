package cn.c2p.mes.module.mes.dal.mysql.product;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.product.ProductDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import cn.c2p.mes.module.mes.controller.admin.product.vo.ProductPageReqVO;

/**
 * 产品定义 Mapper
 *
 * @author QQ
 */
@Mapper
public interface ProductMapper extends BaseMapperX<ProductDO> {

    default PageResult<ProductDO> selectPage(ProductPageReqVO reqVO) {
        LambdaQueryWrapperX<ProductDO> wrapper = new LambdaQueryWrapperX<ProductDO>()
                .eqIfPresent(ProductDO::getCode, reqVO.getCode())
                .likeIfPresent(ProductDO::getName, reqVO.getName())
                .eqIfPresent(ProductDO::getSpec, reqVO.getSpec())
                .eqIfPresent(ProductDO::getUnitId, reqVO.getUnitId())
                .eqIfPresent(ProductDO::getDefaultRouteId, reqVO.getDefaultRouteId())
                .betweenIfPresent(ProductDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ProductDO::getId);
        // 库存预警筛选：stock_qty < stock_warn_qty AND stock_warn_qty IS NOT NULL
        if (Boolean.TRUE.equals(reqVO.getStockWarn())) {
            wrapper.lt(ProductDO::getStockQty, "stock_warn_qty")
                    .isNotNull(ProductDO::getStockWarnQty);
        }
        return selectPage(reqVO, wrapper);
    }

    /**
     * 根据产品编号查询
     */
    default ProductDO selectByCode(String code) {
        return selectOne(new LambdaQueryWrapperX<ProductDO>()
                .eq(ProductDO::getCode, code));
    }

    /**
     * 统计被工单引用次数
     */
    @Select("SELECT COUNT(1) FROM mes_work_order WHERE product_id = #{productId} AND deleted = 0")
    Long selectWorkOrderCountByProductId(@Param("productId") Long productId);

}