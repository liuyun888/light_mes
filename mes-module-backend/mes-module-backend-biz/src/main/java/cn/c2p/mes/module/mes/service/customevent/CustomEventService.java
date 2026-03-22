package cn.c2p.mes.module.mes.service.customevent;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.mes.controller.admin.customevent.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.customevent.CustomEventDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 自定义事件规则（自动化触发配置） Service 接口
 *
 * @author QQ
 */
public interface CustomEventService {

    /**
     * 创建自定义事件规则（自动化触发配置）
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createCustomEvent(@Valid CustomEventSaveReqVO createReqVO);

    /**
     * 更新自定义事件规则（自动化触发配置）
     *
     * @param updateReqVO 更新信息
     */
    void updateCustomEvent(@Valid CustomEventSaveReqVO updateReqVO);

    /**
     * 删除自定义事件规则（自动化触发配置）
     *
     * @param id 编号
     */
    void deleteCustomEvent(Long id);

    /**
     * 获得自定义事件规则（自动化触发配置）
     *
     * @param id 编号
     * @return 自定义事件规则（自动化触发配置）
     */
    CustomEventDO getCustomEvent(Long id);

    /**
     * 获得自定义事件规则（自动化触发配置）分页
     *
     * @param pageReqVO 分页查询
     * @return 自定义事件规则（自动化触发配置）分页
     */
    PageResult<CustomEventDO> getCustomEventPage(CustomEventPageReqVO pageReqVO);

    /**
     * 触发自动化规则（报工创建/审批通过后等场景调用）
     *
     * @param triggerForm task / record
     * @param bizId       业务主键（任务ID或报工ID）
     * @param context     条件求值上下文（字段名与规则中的 field 对齐）
     */
    void triggerEvents(String triggerForm, Long bizId, java.util.Map<String, Object> context);

    /** 启用中的规则列表（引擎用） */
    java.util.List<CustomEventDO> listActiveByTriggerForm(String triggerForm);

}