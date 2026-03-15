package cn.c2p.mes.module.mes.service.recordvalidaterule;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.c2p.mes.module.mes.controller.admin.recordvalidaterule.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.recordvalidaterule.RecordValidateRuleDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.mes.dal.mysql.recordvalidaterule.RecordValidateRuleMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 报工表单提交校验规则 Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class RecordValidateRuleServiceImpl implements RecordValidateRuleService {

    @Resource
    private RecordValidateRuleMapper recordValidateRuleMapper;

    @Override
    public Long createRecordValidateRule(RecordValidateRuleSaveReqVO createReqVO) {
        // 插入
        RecordValidateRuleDO recordValidateRule = BeanUtils.toBean(createReqVO, RecordValidateRuleDO.class);
        recordValidateRuleMapper.insert(recordValidateRule);
        // 返回
        return recordValidateRule.getId();
    }

    @Override
    public void updateRecordValidateRule(RecordValidateRuleSaveReqVO updateReqVO) {
        // 校验存在
        validateRecordValidateRuleExists(updateReqVO.getId());
        // 更新
        RecordValidateRuleDO updateObj = BeanUtils.toBean(updateReqVO, RecordValidateRuleDO.class);
        recordValidateRuleMapper.updateById(updateObj);
    }

    @Override
    public void deleteRecordValidateRule(Long id) {
        // 校验存在
        validateRecordValidateRuleExists(id);
        // 删除
        recordValidateRuleMapper.deleteById(id);
    }

    private void validateRecordValidateRuleExists(Long id) {
        if (recordValidateRuleMapper.selectById(id) == null) {
            throw exception(RECORD_VALIDATE_RULE_NOT_EXISTS);
        }
    }

    @Override
    public RecordValidateRuleDO getRecordValidateRule(Long id) {
        return recordValidateRuleMapper.selectById(id);
    }

    @Override
    public PageResult<RecordValidateRuleDO> getRecordValidateRulePage(RecordValidateRulePageReqVO pageReqVO) {
        return recordValidateRuleMapper.selectPage(pageReqVO);
    }

}