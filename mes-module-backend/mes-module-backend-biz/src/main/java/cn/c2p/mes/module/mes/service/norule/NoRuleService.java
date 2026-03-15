package cn.c2p.mes.module.mes.service.norule;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.mes.controller.admin.norule.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.norule.NoRuleDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 编号规则配置 Service 接口
 *
 * @author QQ
 */
public interface NoRuleService {

    /**
     * 创建编号规则配置
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createNoRule(@Valid NoRuleSaveReqVO createReqVO);

    /**
     * 更新编号规则配置
     *
     * @param updateReqVO 更新信息
     */
    void updateNoRule(@Valid NoRuleSaveReqVO updateReqVO);

    /**
     * 删除编号规则配置
     *
     * @param id 编号
     */
    void deleteNoRule(Long id);

    /**
     * 获得编号规则配置
     *
     * @param id 编号
     * @return 编号规则配置
     */
    NoRuleDO getNoRule(Long id);

    /**
     * 获得编号规则配置分页
     *
     * @param pageReqVO 分页查询
     * @return 编号规则配置分页
     */
    PageResult<NoRuleDO> getNoRulePage(NoRulePageReqVO pageReqVO);

}