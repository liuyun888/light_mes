package cn.c2p.mes.module.mes.service.wagerule;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.mes.controller.admin.wagerule.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.wagerule.WageRuleDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 绩效工资匹配规则 Service 接口
 *
 * @author QQ
 */
public interface WageRuleService {

    // ========== 基础 CRUD，主要给列表页使用 ==========

    /**
     * 创建绩效工资匹配规则
     */
    Long createWageRule(@Valid WageRuleSaveReqVO createReqVO);

    /**
     * 更新绩效工资匹配规则
     */
    void updateWageRule(@Valid WageRuleSaveReqVO updateReqVO);

    /**
     * 删除绩效工资匹配规则
     */
    void deleteWageRule(Long id);

    /**
     * 获得绩效工资匹配规则
     */
    WageRuleDO getWageRule(Long id);

    /**
     * 获得绩效工资匹配规则分页
     */
    PageResult<WageRuleDO> getWageRulePage(WageRulePageReqVO pageReqVO);

    // ========== 按业务文档新增的方法 ==========

    /**
     * 获取当前执行中的规则
     */
    WageRuleDO getActiveRule();

    /**
     * 获取当前草稿规则（可编辑）
     */
    WageRuleDO getDraftRule();

    /**
     * 保存草稿规则：不存在则创建，存在则更新
     *
     * @return 草稿规则 ID
     */
    Long createOrUpdateDraftRule(@Valid WageRuleSaveReqVO reqVO);

    /**
     * 将指定草稿规则生效为执行中
     */
    void activateRule(Long id);

}