package cn.c2p.mes.module.mes.dal.mysql.routeprocedure;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.routeprocedure.RouteProcedureDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.mes.controller.admin.routeprocedure.vo.*;

/**
 * 工艺路线-工序关联（有序） Mapper
 *
 * @author QQ
 */
@Mapper
public interface RouteProcedureMapper extends BaseMapperX<RouteProcedureDO> {

    default List<RouteProcedureDO> selectListByRouteId(Long routeId) {
        return selectList(new LambdaQueryWrapperX<RouteProcedureDO>()
                .eq(RouteProcedureDO::getRouteId, routeId)
                .orderByAsc(RouteProcedureDO::getSeq));
    }

    default PageResult<RouteProcedureDO> selectPage(RouteProcedurePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<RouteProcedureDO>()
                .eqIfPresent(RouteProcedureDO::getRouteId, reqVO.getRouteId())
                .eqIfPresent(RouteProcedureDO::getProcedureId, reqVO.getProcedureId())
                .eqIfPresent(RouteProcedureDO::getSeq, reqVO.getSeq())
                .eqIfPresent(RouteProcedureDO::getPlanQty, reqVO.getPlanQty())
                .eqIfPresent(RouteProcedureDO::getReportRatio, reqVO.getReportRatio())
                .betweenIfPresent(RouteProcedureDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(RouteProcedureDO::getId));
    }

}