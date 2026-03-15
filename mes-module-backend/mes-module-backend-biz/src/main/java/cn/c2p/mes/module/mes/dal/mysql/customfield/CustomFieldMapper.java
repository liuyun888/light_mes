package cn.c2p.mes.module.mes.dal.mysql.customfield;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.customfield.CustomFieldDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.mes.controller.admin.customfield.vo.*;

/**
 * 自定义字段配置（各模块扩展字段定义） Mapper
 *
 * @author QQ
 */
@Mapper
public interface CustomFieldMapper extends BaseMapperX<CustomFieldDO> {

    default PageResult<CustomFieldDO> selectPage(CustomFieldPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CustomFieldDO>()
                .eqIfPresent(CustomFieldDO::getBizType, reqVO.getBizType())
                .eqIfPresent(CustomFieldDO::getFieldKey, reqVO.getFieldKey())
                .likeIfPresent(CustomFieldDO::getFieldName, reqVO.getFieldName())
                .eqIfPresent(CustomFieldDO::getFieldType, reqVO.getFieldType())
                .eqIfPresent(CustomFieldDO::getRequired, reqVO.getRequired())
                .eqIfPresent(CustomFieldDO::getOptions, reqVO.getOptions())
                .eqIfPresent(CustomFieldDO::getFormula, reqVO.getFormula())
                .eqIfPresent(CustomFieldDO::getRefBizType, reqVO.getRefBizType())
                .eqIfPresent(CustomFieldDO::getRefField, reqVO.getRefField())
                .eqIfPresent(CustomFieldDO::getSort, reqVO.getSort())
                .eqIfPresent(CustomFieldDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(CustomFieldDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CustomFieldDO::getId));
    }

}