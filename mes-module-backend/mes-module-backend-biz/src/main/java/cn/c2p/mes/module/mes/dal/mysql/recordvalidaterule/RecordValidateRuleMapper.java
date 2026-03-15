package cn.c2p.mes.module.mes.dal.mysql.recordvalidaterule;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.recordvalidaterule.RecordValidateRuleDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.mes.controller.admin.recordvalidaterule.vo.*;

/**
 * 报工表单提交校验规则 Mapper
 *
 * @author QQ
 */
@Mapper
public interface RecordValidateRuleMapper extends BaseMapperX<RecordValidateRuleDO> {

    default PageResult<RecordValidateRuleDO> selectPage(RecordValidateRulePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<RecordValidateRuleDO>()
                .likeIfPresent(RecordValidateRuleDO::getName, reqVO.getName())
                .eqIfPresent(RecordValidateRuleDO::getStatus, reqVO.getStatus())
                .eqIfPresent(RecordValidateRuleDO::getRuleExpr, reqVO.getRuleExpr())
                .eqIfPresent(RecordValidateRuleDO::getErrorMsg, reqVO.getErrorMsg())
                .eqIfPresent(RecordValidateRuleDO::getSort, reqVO.getSort())
                .betweenIfPresent(RecordValidateRuleDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(RecordValidateRuleDO::getId));
    }

}