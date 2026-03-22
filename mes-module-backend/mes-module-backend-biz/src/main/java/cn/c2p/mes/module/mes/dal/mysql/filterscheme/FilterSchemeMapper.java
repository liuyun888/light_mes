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

    /**
     * 适用于当前用户：全部人可见，或指定人员中包含 userId
     */
    default List<FilterSchemeDO> selectApplicableForUser(Long userId) {
        if (userId == null) {
            return Collections.emptyList();
        }
        return selectList(new LambdaQueryWrapperX<FilterSchemeDO>()
                .and(w -> w.eq(FilterSchemeDO::getScopeType, 1)
                        .or(w2 -> w2.eq(FilterSchemeDO::getScopeType, 2)
                                .apply("JSON_CONTAINS(COALESCE(scope_user_ids, '[]'), JSON_ARRAY({0}))", userId)))
                .orderByDesc(FilterSchemeDO::getId));
    }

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