package cn.c2p.mes.module.mes.service.customform;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.c2p.mes.module.mes.controller.admin.customform.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.customform.CustomFormDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.mes.dal.mysql.customform.CustomFormMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 自定义表单单据（批量工单来源） Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class CustomFormServiceImpl implements CustomFormService {

    @Resource
    private CustomFormMapper customFormMapper;

    @Override
    public Long createCustomForm(CustomFormSaveReqVO createReqVO) {
        // 插入
        CustomFormDO customForm = BeanUtils.toBean(createReqVO, CustomFormDO.class);
        customFormMapper.insert(customForm);
        // 返回
        return customForm.getId();
    }

    @Override
    public void updateCustomForm(CustomFormSaveReqVO updateReqVO) {
        // 校验存在
        validateCustomFormExists(updateReqVO.getId());
        // 更新
        CustomFormDO updateObj = BeanUtils.toBean(updateReqVO, CustomFormDO.class);
        customFormMapper.updateById(updateObj);
    }

    @Override
    public void deleteCustomForm(Long id) {
        // 校验存在
        validateCustomFormExists(id);
        // 删除
        customFormMapper.deleteById(id);
    }

    private void validateCustomFormExists(Long id) {
        if (customFormMapper.selectById(id) == null) {
            throw exception(CUSTOM_FORM_NOT_EXISTS);
        }
    }

    @Override
    public CustomFormDO getCustomForm(Long id) {
        return customFormMapper.selectById(id);
    }

    @Override
    public PageResult<CustomFormDO> getCustomFormPage(CustomFormPageReqVO pageReqVO) {
        return customFormMapper.selectPage(pageReqVO);
    }

}