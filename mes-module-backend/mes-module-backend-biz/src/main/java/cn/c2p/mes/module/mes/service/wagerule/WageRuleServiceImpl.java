package cn.c2p.mes.module.mes.service.wagerule;

import cn.c2p.mes.module.mes.service.wageconfig.WageConfigService;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.Objects;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.module.mes.controller.admin.wagerule.vo.WageRulePageReqVO;
import cn.c2p.mes.module.mes.controller.admin.wagerule.vo.WageRuleSaveReqVO;
import cn.c2p.mes.module.mes.dal.dataobject.wagerule.WageRuleDO;
import cn.c2p.mes.module.mes.dal.mysql.wagerule.WageRuleMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.WAGE_RULE_NOT_DRAFT;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.WAGE_RULE_NOT_EXISTS;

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
    @Resource
    @Lazy
    private WageConfigService wageConfigService;

    @Override
    public Long createWageRule(WageRuleSaveReqVO createReqVO) {
        WageRuleDO wageRule = BeanUtils.toBean(createReqVO, WageRuleDO.class);
        wageRuleMapper.insert(wageRule);
        return wageRule.getId();
    }

    @Override
    public void updateWageRule(WageRuleSaveReqVO updateReqVO) {
        validateWageRuleExists(updateReqVO.getId());
        WageRuleDO updateObj = BeanUtils.toBean(updateReqVO, WageRuleDO.class);
        wageRuleMapper.updateById(updateObj);
    }

    @Override
    public void deleteWageRule(Long id) {
        validateWageRuleExists(id);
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

    // ========== 业务规则：草稿 / 执行中管理 ==========

    @Override
    public WageRuleDO getActiveRule() {
        return wageRuleMapper.selectActiveRule();
    }

    @Override
    public WageRuleDO getDraftRule() {
        return wageRuleMapper.selectDraftRule();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrUpdateDraftRule(WageRuleSaveReqVO reqVO) {
        WageRuleDO draft = wageRuleMapper.selectDraftRule();
        if (draft == null) {
            WageRuleDO insert = BeanUtils.toBean(reqVO, WageRuleDO.class);
            insert.setStatus(0);
            wageRuleMapper.insert(insert);
            return insert.getId();
        }
        WageRuleDO update = BeanUtils.toBean(reqVO, WageRuleDO.class);
        update.setId(draft.getId());
        update.setStatus(0);
        wageRuleMapper.updateById(update);
        return draft.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void activateRule(Long id) {
        WageRuleDO rule = wageRuleMapper.selectById(id);
        if (rule == null) {
            throw exception(WAGE_RULE_NOT_EXISTS);
        }
        if (!Objects.equals(rule.getStatus(), 0)) {
            throw exception(WAGE_RULE_NOT_DRAFT);
        }

        WageRuleDO active = wageRuleMapper.selectActiveRule();

        boolean dimensionChanged;
        if (active == null) {
            dimensionChanged = true;
        } else {
            String oldDim = active.getDimensions() == null ? "" : active.getDimensions().trim();
            String newDim = rule.getDimensions() == null ? "" : rule.getDimensions().trim();
            dimensionChanged = !Objects.equals(oldDim, newDim);
        }

        if (active != null) {
            WageRuleDO updateOld = new WageRuleDO();
            updateOld.setId(active.getId());
            updateOld.setStatus(0);
            wageRuleMapper.updateById(updateOld);
        }

        WageRuleDO updateNew = new WageRuleDO();
        updateNew.setId(rule.getId());
        updateNew.setStatus(1);
        wageRuleMapper.updateById(updateNew);

        if (dimensionChanged) {
            wageConfigService.deleteAllWageConfig();
        }
    }
}