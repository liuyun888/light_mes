package cn.c2p.mes.module.mes.dal.mysql.wagerule;

import java.util.List;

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
                .likeIfPresent(WageRuleDO::getDimensions, reqVO.getDimensions())
                .likeIfPresent(WageRuleDO::getPriority, reqVO.getPriority())
                .eqIfPresent(WageRuleDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(WageRuleDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(WageRuleDO::getId));
    }

    /**
     * 查询当前执行中的规则（status=1），按创建时间倒序取一条
     */
    default WageRuleDO selectActiveRule() {
        return selectOne(new LambdaQueryWrapperX<WageRuleDO>()
                .eq(WageRuleDO::getStatus, 1)
                .orderByDesc(WageRuleDO::getId)
                .last("LIMIT 1"));
    }

    /**
     * 查询当前草稿规则（status=0），按创建时间倒序取一条
     */
    default WageRuleDO selectDraftRule() {
        return selectOne(new LambdaQueryWrapperX<WageRuleDO>()
                .eq(WageRuleDO::getStatus, 0)
                .orderByDesc(WageRuleDO::getId)
                .last("LIMIT 1"));
    }

    /**
     * 将所有执行中规则置为草稿
     */
    default void resetActiveToDraft() {
        WageRuleDO update = new WageRuleDO();
        update.setStatus(0);
        update(update, new LambdaQueryWrapperX<WageRuleDO>()
                .eq(WageRuleDO::getStatus, 1));
    }

}