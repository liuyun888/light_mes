package cn.c2p.mes.module.mes.service.product;

import jakarta.validation.Valid;
import cn.c2p.mes.module.mes.controller.admin.product.vo.ProductPageReqVO;
import cn.c2p.mes.module.mes.controller.admin.product.vo.ProductRespVO;
import cn.c2p.mes.module.mes.controller.admin.product.vo.ProductSaveReqVO;
import cn.c2p.mes.module.mes.dal.dataobject.product.ProductDO;
import cn.c2p.mes.framework.common.pojo.PageResult;

/**
 * 产品定义 Service 接口
 *
 * @author QQ
 */
public interface ProductService {

    /**
     * 创建产品定义
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createProduct(@Valid ProductSaveReqVO createReqVO);

    /**
     * 更新产品定义
     *
     * @param updateReqVO 更新信息
     */
    void updateProduct(@Valid ProductSaveReqVO updateReqVO);

    /**
     * 删除产品定义
     *
     * @param id 编号
     */
    void deleteProduct(Long id);

    /**
     * 获得产品定义
     *
     * @param id 编号
     * @return 产品定义
     */
    ProductDO getProduct(Long id);

    /**
     * 获得产品定义分页（含单位/工艺路线名称）
     *
     * @param pageReqVO 分页查询
     * @return 产品定义分页
     */
    PageResult<ProductRespVO> getProductPage(ProductPageReqVO pageReqVO);

}