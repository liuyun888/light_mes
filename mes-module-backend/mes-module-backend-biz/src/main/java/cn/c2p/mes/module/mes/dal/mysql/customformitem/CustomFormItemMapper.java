package cn.c2p.mes.module.mes.dal.mysql.customformitem;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.customformitem.CustomFormItemDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.mes.controller.admin.customformitem.vo.*;

/**
 * 自定义表单明细（每行对应一个工单） Mapper
 *
 * @author QQ
 */
@Mapper
public interface CustomFormItemMapper extends BaseMapperX<CustomFormItemDO> {

    default PageResult<CustomFormItemDO> selectPage(CustomFormItemPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CustomFormItemDO>()
                .eqIfPresent(CustomFormItemDO::getFormId, reqVO.getFormId())
                .eqIfPresent(CustomFormItemDO::getProductId, reqVO.getProductId())
                .likeIfPresent(CustomFormItemDO::getProductName, reqVO.getProductName())
                .eqIfPresent(CustomFormItemDO::getPlanQty, reqVO.getPlanQty())
                .eqIfPresent(CustomFormItemDO::getWorkOrderId, reqVO.getWorkOrderId())
                .eqIfPresent(CustomFormItemDO::getCustomFields, reqVO.getCustomFields())
                .betweenIfPresent(CustomFormItemDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CustomFormItemDO::getId));
    }

}