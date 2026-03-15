package cn.c2p.mes.module.mes.service.customformitem;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.c2p.mes.module.mes.controller.admin.customformitem.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.customformitem.CustomFormItemDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.mes.dal.mysql.customformitem.CustomFormItemMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 自定义表单明细（每行对应一个工单） Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class CustomFormItemServiceImpl implements CustomFormItemService {

    @Resource
    private CustomFormItemMapper customFormItemMapper;

    @Override
    public Long createCustomFormItem(CustomFormItemSaveReqVO createReqVO) {
        // 插入
        CustomFormItemDO customFormItem = BeanUtils.toBean(createReqVO, CustomFormItemDO.class);
        customFormItemMapper.insert(customFormItem);
        // 返回
        return customFormItem.getId();
    }

    @Override
    public void updateCustomFormItem(CustomFormItemSaveReqVO updateReqVO) {
        // 校验存在
        validateCustomFormItemExists(updateReqVO.getId());
        // 更新
        CustomFormItemDO updateObj = BeanUtils.toBean(updateReqVO, CustomFormItemDO.class);
        customFormItemMapper.updateById(updateObj);
    }

    @Override
    public void deleteCustomFormItem(Long id) {
        // 校验存在
        validateCustomFormItemExists(id);
        // 删除
        customFormItemMapper.deleteById(id);
    }

    private void validateCustomFormItemExists(Long id) {
        if (customFormItemMapper.selectById(id) == null) {
            throw exception(CUSTOM_FORM_ITEM_NOT_EXISTS);
        }
    }

    @Override
    public CustomFormItemDO getCustomFormItem(Long id) {
        return customFormItemMapper.selectById(id);
    }

    @Override
    public PageResult<CustomFormItemDO> getCustomFormItemPage(CustomFormItemPageReqVO pageReqVO) {
        return customFormItemMapper.selectPage(pageReqVO);
    }

}