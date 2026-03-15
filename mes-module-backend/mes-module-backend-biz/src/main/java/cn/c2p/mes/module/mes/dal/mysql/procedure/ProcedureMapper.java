package cn.c2p.mes.module.mes.dal.mysql.procedure;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.procedure.ProcedureDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.mes.controller.admin.procedure.vo.*;

/**
 * 工序定义 Mapper
 *
 * @author QQ
 */
@Mapper
public interface ProcedureMapper extends BaseMapperX<ProcedureDO> {

    default PageResult<ProcedureDO> selectPage(ProcedurePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ProcedureDO>()
                .likeIfPresent(ProcedureDO::getName, reqVO.getName())
                .eqIfPresent(ProcedureDO::getPricingType, reqVO.getPricingType())
                .eqIfPresent(ProcedureDO::getReportRatio, reqVO.getReportRatio())
                .eqIfPresent(ProcedureDO::getAllowedUsers, reqVO.getAllowedUsers())
                .eqIfPresent(ProcedureDO::getDefectItemIds, reqVO.getDefectItemIds())
                .eqIfPresent(ProcedureDO::getCollectFields, reqVO.getCollectFields())
                .eqIfPresent(ProcedureDO::getGuideContent, reqVO.getGuideContent())
                .eqIfPresent(ProcedureDO::getGuideImages, reqVO.getGuideImages())
                .eqIfPresent(ProcedureDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(ProcedureDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ProcedureDO::getId));
    }

}