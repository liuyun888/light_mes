package cn.c2p.mes.module.mes.service.norule;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.c2p.mes.module.mes.controller.admin.norule.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.norule.NoRuleDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.mes.dal.mysql.norule.NoRuleMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 编号规则配置 Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class NoRuleServiceImpl implements NoRuleService {

    @Resource
    private NoRuleMapper noRuleMapper;

    @Override
    public Long createNoRule(NoRuleSaveReqVO createReqVO) {
        // 插入
        NoRuleDO noRule = BeanUtils.toBean(createReqVO, NoRuleDO.class);
        noRuleMapper.insert(noRule);
        // 返回
        return noRule.getId();
    }

    @Override
    public void updateNoRule(NoRuleSaveReqVO updateReqVO) {
        // 校验存在
        validateNoRuleExists(updateReqVO.getId());
        // 更新
        NoRuleDO updateObj = BeanUtils.toBean(updateReqVO, NoRuleDO.class);
        noRuleMapper.updateById(updateObj);
    }

    @Override
    public void deleteNoRule(Long id) {
        // 校验存在
        validateNoRuleExists(id);
        // 删除
        noRuleMapper.deleteById(id);
    }

    private void validateNoRuleExists(Long id) {
        if (noRuleMapper.selectById(id) == null) {
            throw exception(NO_RULE_NOT_EXISTS);
        }
    }

    @Override
    public NoRuleDO getNoRule(Long id) {
        return noRuleMapper.selectById(id);
    }

    @Override
    public PageResult<NoRuleDO> getNoRulePage(NoRulePageReqVO pageReqVO) {
        return noRuleMapper.selectPage(pageReqVO);
    }

}