package cn.c2p.mes.module.mes.service.customfield;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.c2p.mes.module.mes.controller.admin.customfield.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.customfield.CustomFieldDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.mes.dal.mysql.customfield.CustomFieldMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 自定义字段配置（各模块扩展字段定义） Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class CustomFieldServiceImpl implements CustomFieldService {

    @Resource
    private CustomFieldMapper customFieldMapper;

    @Override
    public Long createCustomField(CustomFieldSaveReqVO createReqVO) {
        // 插入
        CustomFieldDO customField = BeanUtils.toBean(createReqVO, CustomFieldDO.class);
        customFieldMapper.insert(customField);
        // 返回
        return customField.getId();
    }

    @Override
    public void updateCustomField(CustomFieldSaveReqVO updateReqVO) {
        // 校验存在
        validateCustomFieldExists(updateReqVO.getId());
        // 更新
        CustomFieldDO updateObj = BeanUtils.toBean(updateReqVO, CustomFieldDO.class);
        customFieldMapper.updateById(updateObj);
    }

    @Override
    public void deleteCustomField(Long id) {
        // 校验存在
        validateCustomFieldExists(id);
        // 删除
        customFieldMapper.deleteById(id);
    }

    private void validateCustomFieldExists(Long id) {
        if (customFieldMapper.selectById(id) == null) {
            throw exception(CUSTOM_FIELD_NOT_EXISTS);
        }
    }

    @Override
    public CustomFieldDO getCustomField(Long id) {
        return customFieldMapper.selectById(id);
    }

    @Override
    public PageResult<CustomFieldDO> getCustomFieldPage(CustomFieldPageReqVO pageReqVO) {
        return customFieldMapper.selectPage(pageReqVO);
    }

}