package cn.c2p.mes.module.mes.service.customformconfig;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.c2p.mes.module.mes.controller.admin.customformconfig.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.customformconfig.CustomFormConfigDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.mes.dal.mysql.customformconfig.CustomFormConfigMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 自定义表单配置（功能开关） Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class CustomFormConfigServiceImpl implements CustomFormConfigService {

    @Resource
    private CustomFormConfigMapper customFormConfigMapper;

    @Override
    public Long createCustomFormConfig(CustomFormConfigSaveReqVO createReqVO) {
        // 插入
        CustomFormConfigDO customFormConfig = BeanUtils.toBean(createReqVO, CustomFormConfigDO.class);
        customFormConfigMapper.insert(customFormConfig);
        // 返回
        return customFormConfig.getId();
    }

    @Override
    public void updateCustomFormConfig(CustomFormConfigSaveReqVO updateReqVO) {
        // 校验存在
        validateCustomFormConfigExists(updateReqVO.getId());
        // 更新
        CustomFormConfigDO updateObj = BeanUtils.toBean(updateReqVO, CustomFormConfigDO.class);
        customFormConfigMapper.updateById(updateObj);
    }

    @Override
    public void deleteCustomFormConfig(Long id) {
        // 校验存在
        validateCustomFormConfigExists(id);
        // 删除
        customFormConfigMapper.deleteById(id);
    }

    private void validateCustomFormConfigExists(Long id) {
        if (customFormConfigMapper.selectById(id) == null) {
            throw exception(CUSTOM_FORM_CONFIG_NOT_EXISTS);
        }
    }

    @Override
    public CustomFormConfigDO getCustomFormConfig(Long id) {
        return customFormConfigMapper.selectById(id);
    }

    @Override
    public PageResult<CustomFormConfigDO> getCustomFormConfigPage(CustomFormConfigPageReqVO pageReqVO) {
        return customFormConfigMapper.selectPage(pageReqVO);
    }

}