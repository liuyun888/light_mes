package cn.c2p.mes.module.mes.service.recordvalidaterule;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.mes.controller.admin.recordvalidaterule.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.recordvalidaterule.RecordValidateRuleDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 报工表单提交校验规则 Service 接口
 *
 * @author QQ
 */
public interface RecordValidateRuleService {

    /**
     * 创建报工表单提交校验规则
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createRecordValidateRule(@Valid RecordValidateRuleSaveReqVO createReqVO);

    /**
     * 更新报工表单提交校验规则
     *
     * @param updateReqVO 更新信息
     */
    void updateRecordValidateRule(@Valid RecordValidateRuleSaveReqVO updateReqVO);

    /**
     * 删除报工表单提交校验规则
     *
     * @param id 编号
     */
    void deleteRecordValidateRule(Long id);

    /**
     * 获得报工表单提交校验规则
     *
     * @param id 编号
     * @return 报工表单提交校验规则
     */
    RecordValidateRuleDO getRecordValidateRule(Long id);

    /**
     * 获得报工表单提交校验规则分页
     *
     * @param pageReqVO 分页查询
     * @return 报工表单提交校验规则分页
     */
    PageResult<RecordValidateRuleDO> getRecordValidateRulePage(RecordValidateRulePageReqVO pageReqVO);

}