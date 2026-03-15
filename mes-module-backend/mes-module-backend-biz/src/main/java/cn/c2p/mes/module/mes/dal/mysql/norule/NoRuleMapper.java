package cn.c2p.mes.module.mes.dal.mysql.norule;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.norule.NoRuleDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.mes.controller.admin.norule.vo.*;

/**
 * 编号规则配置 Mapper
 *
 * @author QQ
 */
@Mapper
public interface NoRuleMapper extends BaseMapperX<NoRuleDO> {

    default PageResult<NoRuleDO> selectPage(NoRulePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<NoRuleDO>()
                .eqIfPresent(NoRuleDO::getBizType, reqVO.getBizType())
                .eqIfPresent(NoRuleDO::getPrefix, reqVO.getPrefix())
                .betweenIfPresent(NoRuleDO::getHasDate, reqVO.getHasDate())
                .eqIfPresent(NoRuleDO::getDateFormat, reqVO.getDateFormat())
                .eqIfPresent(NoRuleDO::getSeqLength, reqVO.getSeqLength())
                .eqIfPresent(NoRuleDO::getSeqReset, reqVO.getSeqReset())
                .eqIfPresent(NoRuleDO::getPreview, reqVO.getPreview())
                .betweenIfPresent(NoRuleDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(NoRuleDO::getId));
    }

}