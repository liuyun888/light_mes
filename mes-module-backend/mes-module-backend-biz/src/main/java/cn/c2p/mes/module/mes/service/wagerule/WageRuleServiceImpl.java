package cn.c2p.mes.module.mes.service.wagerule;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.c2p.mes.module.mes.controller.admin.wagerule.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.wagerule.WageRuleDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.mes.dal.mysql.wagerule.WageRuleMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 绩效工资匹配规则 Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class WageRuleServiceImpl implements WageRuleService {

    @Resource
    private WageRuleMapper wageRuleMapper;

    @Override
    public Long createWageRule(WageRuleSaveReqVO createReqVO) {
        // 插入
        WageRuleDO wageRule = BeanUtils.toBean(createReqVO, WageRuleDO.class);
        wageRuleMapper.insert(wageRule);
        // 返回
        return wageRule.getId();
    }

    @Override
    public void updateWageRule(WageRuleSaveReqVO updateReqVO) {
        // 校验存在
        validateWageRuleExists(updateReqVO.getId());
        // 更新
        WageRuleDO updateObj = BeanUtils.toBean(updateReqVO, WageRuleDO.class);
        wageRuleMapper.updateById(updateObj);
    }

    @Override
    public void deleteWageRule(Long id) {
        // 校验存在
        validateWageRuleExists(id);
        // 删除
        wageRuleMapper.deleteById(id);
    }

    private void validateWageRuleExists(Long id) {
        if (wageRuleMapper.selectById(id) == null) {
            throw exception(WAGE_RULE_NOT_EXISTS);
        }
    }

    @Override
    public WageRuleDO getWageRule(Long id) {
        return wageRuleMapper.selectById(id);
    }

    @Override
    public PageResult<WageRuleDO> getWageRulePage(WageRulePageReqVO pageReqVO) {
        return wageRuleMapper.selectPage(pageReqVO);
    }

}