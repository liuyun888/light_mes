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

    /**
     * 创建绩效工资匹配规则
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createWageRule(@Valid WageRuleSaveReqVO createReqVO);

    /**
     * 更新绩效工资匹配规则
     *
     * @param updateReqVO 更新信息
     */
    void updateWageRule(@Valid WageRuleSaveReqVO updateReqVO);

    /**
     * 删除绩效工资匹配规则
     *
     * @param id 编号
     */
    void deleteWageRule(Long id);

    /**
     * 获得绩效工资匹配规则
     *
     * @param id 编号
     * @return 绩效工资匹配规则
     */
    WageRuleDO getWageRule(Long id);

    /**
     * 获得绩效工资匹配规则分页
     *
     * @param pageReqVO 分页查询
     * @return 绩效工资匹配规则分页
     */
    PageResult<WageRuleDO> getWageRulePage(WageRulePageReqVO pageReqVO);

}