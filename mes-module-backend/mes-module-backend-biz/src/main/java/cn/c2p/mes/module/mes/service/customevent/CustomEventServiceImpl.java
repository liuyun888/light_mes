package cn.c2p.mes.module.mes.service.customevent;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.module.mes.controller.admin.customevent.vo.CustomEventPageReqVO;
import cn.c2p.mes.module.mes.controller.admin.customevent.vo.CustomEventSaveReqVO;
import cn.c2p.mes.module.mes.dal.dataobject.customevent.CustomEventDO;
import cn.c2p.mes.module.mes.dal.dataobject.task.TaskDO;
import cn.c2p.mes.module.mes.dal.mysql.customevent.CustomEventMapper;
import cn.c2p.mes.module.mes.dal.mysql.task.TaskMapper;
import cn.c2p.mes.module.mes.service.workorder.WorkOrderService;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.CUSTOM_EVENT_NOT_EXISTS;

/**
 * 自定义事件规则（自动化触发配置） Service 实现类
 */
@Slf4j
@Service
@Validated
public class CustomEventServiceImpl implements CustomEventService {

    @Resource
    private CustomEventMapper customEventMapper;
    @Resource
    private TaskMapper taskMapper;
    @Resource
    @Lazy
    private WorkOrderService workOrderService;

    @Override
    public Long createCustomEvent(CustomEventSaveReqVO createReqVO) {
        CustomEventDO customEvent = BeanUtils.toBean(createReqVO, CustomEventDO.class);
        customEventMapper.insert(customEvent);
        return customEvent.getId();
    }

    @Override
    public void updateCustomEvent(CustomEventSaveReqVO updateReqVO) {
        validateCustomEventExists(updateReqVO.getId());
        CustomEventDO updateObj = BeanUtils.toBean(updateReqVO, CustomEventDO.class);
        customEventMapper.updateById(updateObj);
    }

    @Override
    public void deleteCustomEvent(Long id) {
        validateCustomEventExists(id);
        customEventMapper.deleteById(id);
    }

    private void validateCustomEventExists(Long id) {
        if (customEventMapper.selectById(id) == null) {
            throw exception(CUSTOM_EVENT_NOT_EXISTS);
        }
    }

    @Override
    public CustomEventDO getCustomEvent(Long id) {
        return customEventMapper.selectById(id);
    }

    @Override
    public PageResult<CustomEventDO> getCustomEventPage(CustomEventPageReqVO pageReqVO) {
        return customEventMapper.selectPage(pageReqVO);
    }

    @Override
    public void triggerEvents(String triggerForm, Long bizId, Map<String, Object> context) {
        List<CustomEventDO> rules = customEventMapper.selectEnabledByTriggerForm(triggerForm);
        if (CollUtil.isEmpty(rules)) {
            return;
        }
        if (context != null) {
            context.putIfAbsent("biz_id", bizId);
        }
        for (CustomEventDO rule : rules) {
            try {
                if (!matchConditions(rule, context)) {
                    continue;
                }
                executeAction(rule, context);
            } catch (Exception e) {
                log.warn("[CustomEvent] rule id={} name={} : {}", rule.getId(), rule.getName(), e.getMessage());
            }
        }
    }

    @Override
    public List<CustomEventDO> listActiveByTriggerForm(String triggerForm) {
        return customEventMapper.selectEnabledByTriggerForm(triggerForm);
    }

    private boolean matchConditions(CustomEventDO rule, Map<String, Object> ctx) {
        if (StrUtil.isBlank(rule.getTriggerCondition())) {
            return true;
        }
        if (ctx == null) {
            return false;
        }
        try {
            JSONArray arr = JSONUtil.parseArray(rule.getTriggerCondition());
            for (int i = 0; i < arr.size(); i++) {
                JSONObject o = arr.getJSONObject(i);
                String field = o.getStr("field");
                String op = o.getStr("op");
                String expect = o.getStr("value");
                Object actual = resolveContext(ctx, field);
                if (!compare(actual, op, expect)) {
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            log.warn("[CustomEvent] condition parse: {}", e.getMessage());
            return false;
        }
    }

    private static Object resolveContext(Map<String, Object> ctx, String field) {
        if (field == null) {
            return null;
        }
        if (ctx.containsKey(field)) {
            return ctx.get(field);
        }
        for (Map.Entry<String, Object> e : ctx.entrySet()) {
            if (e.getKey() != null && e.getKey().equalsIgnoreCase(field)) {
                return e.getValue();
            }
        }
        return null;
    }

    private static boolean compare(Object actual, String op, String expect) {
        String o = op != null ? op.trim() : "==";
        String a = actual == null ? "" : String.valueOf(actual).trim();
        String e = expect == null ? "" : expect.trim();
        if ("==".equals(o)) {
            return Objects.equals(a, e);
        }
        if ("!=".equals(o)) {
            return !Objects.equals(a, e);
        }
        if ("contains".equalsIgnoreCase(o)) {
            return a.contains(e);
        }
        try {
            BigDecimal ba = new BigDecimal(a);
            BigDecimal be = new BigDecimal(e);
            if (">".equals(o)) {
                return ba.compareTo(be) > 0;
            }
            if ("<".equals(o)) {
                return ba.compareTo(be) < 0;
            }
            if (">=".equals(o)) {
                return ba.compareTo(be) >= 0;
            }
            if ("<=".equals(o)) {
                return ba.compareTo(be) <= 0;
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    private void executeAction(CustomEventDO rule, Map<String, Object> ctx) {
        if (ctx == null) {
            return;
        }
        String action = rule.getExecAction();
        String filter = rule.getExecFilter();
        if ("finish_work_order".equals(action)) {
            Object wid = ctx.get("work_order_id");
            if (wid instanceof Number n) {
                workOrderService.finishWorkOrder(n.longValue());
            }
        } else if ("finish_task".equals(action)) {
            Object tid = ctx.get("task_id");
            if (tid instanceof Number n) {
                TaskDO p = new TaskDO();
                p.setId(n.longValue());
                p.setStatus(2);
                taskMapper.updateById(p);
            }
        } else if ("start_task".equals(action) && "next_procedure".equals(filter)) {
            Object tid = ctx.get("task_id");
            if (!(tid instanceof Number n)) {
                return;
            }
            TaskDO cur = taskMapper.selectById(n.longValue());
            if (cur == null) {
                return;
            }
            TaskDO next = taskMapper.selectByWorkOrderIdAndSeq(cur.getWorkOrderId(), cur.getSeq() + 1);
            if (next == null) {
                return;
            }
            TaskDO p = new TaskDO();
            p.setId(next.getId());
            p.setStatus(1);
            taskMapper.updateById(p);
        }
    }

}
