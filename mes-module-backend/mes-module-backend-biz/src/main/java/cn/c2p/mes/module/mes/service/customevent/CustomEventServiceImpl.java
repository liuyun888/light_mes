package cn.c2p.mes.module.mes.service.customevent;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.c2p.mes.module.mes.controller.admin.customevent.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.customevent.CustomEventDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.mes.dal.mysql.customevent.CustomEventMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 自定义事件规则（自动化触发配置） Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class CustomEventServiceImpl implements CustomEventService {

    @Resource
    private CustomEventMapper customEventMapper;

    @Override
    public Long createCustomEvent(CustomEventSaveReqVO createReqVO) {
        // 插入
        CustomEventDO customEvent = BeanUtils.toBean(createReqVO, CustomEventDO.class);
        customEventMapper.insert(customEvent);
        // 返回
        return customEvent.getId();
    }

    @Override
    public void updateCustomEvent(CustomEventSaveReqVO updateReqVO) {
        // 校验存在
        validateCustomEventExists(updateReqVO.getId());
        // 更新
        CustomEventDO updateObj = BeanUtils.toBean(updateReqVO, CustomEventDO.class);
        customEventMapper.updateById(updateObj);
    }

    @Override
    public void deleteCustomEvent(Long id) {
        // 校验存在
        validateCustomEventExists(id);
        // 删除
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

}