package cn.c2p.mes.module.mes.dal.mysql.wagerule;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.wagerule.WageRuleDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.mes.controller.admin.wagerule.vo.*;

/**
 * 绩效工资匹配规则 Mapper
 *
 * @author QQ
 */
@Mapper
public interface WageRuleMapper extends BaseMapperX<WageRuleDO> {

    default PageResult<WageRuleDO> selectPage(WageRulePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<WageRuleDO>()
                .eqIfPresent(WageRuleDO::getStatus, reqVO.getStatus())
                .eqIfPresent(WageRuleDO::getDimensions, reqVO.getDimensions())
                .eqIfPresent(WageRuleDO::getPriority, reqVO.getPriority())
                .eqIfPresent(WageRuleDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(WageRuleDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(WageRuleDO::getId));
    }

}