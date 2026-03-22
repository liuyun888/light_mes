package cn.c2p.mes.module.mes.dal.mysql.wageconfig;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.wageconfig.WageConfigDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.mes.controller.admin.wageconfig.vo.*;

/**
 * 绩效工资配置（工价明细） Mapper
 *
 * @author QQ
 */
@Mapper
public interface WageConfigMapper extends BaseMapperX<WageConfigDO> {

    default long selectCountByDimensions(Long productId, Long procedureId, Long userId, Long excludeId) {
        LambdaQueryWrapperX<WageConfigDO> w = new LambdaQueryWrapperX<>();
        if (productId == null) {
            w.isNull(WageConfigDO::getProductId);
        } else {
            w.eq(WageConfigDO::getProductId, productId);
        }
        if (procedureId == null) {
            w.isNull(WageConfigDO::getProcedureId);
        } else {
            w.eq(WageConfigDO::getProcedureId, procedureId);
        }
        if (userId == null) {
            w.isNull(WageConfigDO::getUserId);
        } else {
            w.eq(WageConfigDO::getUserId, userId);
        }
        if (excludeId != null) {
            w.ne(WageConfigDO::getId, excludeId);
        }
        return selectCount(w);
    }

    default PageResult<WageConfigDO> selectPage(WageConfigPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<WageConfigDO>()
                .eqIfPresent(WageConfigDO::getProductId, reqVO.getProductId())
                .eqIfPresent(WageConfigDO::getProcedureId, reqVO.getProcedureId())
                .eqIfPresent(WageConfigDO::getUserId, reqVO.getUserId())
                .eqIfPresent(WageConfigDO::getPricingType, reqVO.getPricingType())
                .eqIfPresent(WageConfigDO::getUnitPrice, reqVO.getUnitPrice())
                .eqIfPresent(WageConfigDO::getStdQtyPerHour, reqVO.getStdQtyPerHour())
                .eqIfPresent(WageConfigDO::getStdMinutesPerItem, reqVO.getStdMinutesPerItem())
                .eqIfPresent(WageConfigDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(WageConfigDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(WageConfigDO::getId));
    }

}