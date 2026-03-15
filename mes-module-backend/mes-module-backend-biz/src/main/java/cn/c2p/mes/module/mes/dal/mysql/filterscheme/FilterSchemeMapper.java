package cn.c2p.mes.module.mes.dal.mysql.filterscheme;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.filterscheme.FilterSchemeDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.mes.controller.admin.filterscheme.vo.*;

/**
 * 筛选方案（APP端数据可见范围控制） Mapper
 *
 * @author QQ
 */
@Mapper
public interface FilterSchemeMapper extends BaseMapperX<FilterSchemeDO> {

    default PageResult<FilterSchemeDO> selectPage(FilterSchemePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<FilterSchemeDO>()
                .likeIfPresent(FilterSchemeDO::getName, reqVO.getName())
                .eqIfPresent(FilterSchemeDO::getBizType, reqVO.getBizType())
                .eqIfPresent(FilterSchemeDO::getScopeType, reqVO.getScopeType())
                .eqIfPresent(FilterSchemeDO::getScopeUserIds, reqVO.getScopeUserIds())
                .eqIfPresent(FilterSchemeDO::getConditions, reqVO.getConditions())
                .betweenIfPresent(FilterSchemeDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(FilterSchemeDO::getId));
    }

}