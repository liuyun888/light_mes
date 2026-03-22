package cn.c2p.mes.module.mes.dal.mysql.product;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.product.ProductDO;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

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
     * 小程序选品：按编号/名称模糊，限制条数
     */
    default List<ProductDO> selectListByKeywordForStock(String keyword, int limit) {
        if (StrUtil.isBlank(keyword)) {
            return Collections.emptyList();
        }
        int lim = limit < 1 ? 20 : Math.min(limit, 50);
        LambdaQueryWrapper<ProductDO> w = new LambdaQueryWrapperX<ProductDO>()
                .and(kw -> kw.like(ProductDO::getCode, keyword).or().like(ProductDO::getName, keyword))
                .orderByDesc(ProductDO::getId)
                .last("LIMIT " + lim);
        return selectList(w);
    }

    /**
     * 统计被工单引用次数
     */
    @Select("SELECT COUNT(1) FROM mes_work_order WHERE product_id = #{productId} AND deleted = 0")
    Long selectWorkOrderCountByProductId(@Param("productId") Long productId);

    /**
     * 原子增减库存；出库时 delta 为负，若结果 &lt; 0 则更新行数为 0（库存不足）
     */
    @Update("""
            UPDATE mes_product
            SET stock_qty = IFNULL(stock_qty, 0) + #{delta}
            WHERE id = #{productId} AND deleted = 0
              AND IFNULL(stock_qty, 0) + #{delta} >= 0
            """)
    int incrementStockQty(@Param("productId") Long productId, @Param("delta") BigDecimal delta);

}