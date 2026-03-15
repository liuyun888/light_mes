package cn.c2p.mes.module.mes.service.wageconfig;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.c2p.mes.module.mes.controller.admin.wageconfig.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.wageconfig.WageConfigDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.mes.dal.mysql.wageconfig.WageConfigMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 绩效工资配置（工价明细） Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class WageConfigServiceImpl implements WageConfigService {

    @Resource
    private WageConfigMapper wageConfigMapper;

    @Override
    public Long createWageConfig(WageConfigSaveReqVO createReqVO) {
        // 插入
        WageConfigDO wageConfig = BeanUtils.toBean(createReqVO, WageConfigDO.class);
        wageConfigMapper.insert(wageConfig);
        // 返回
        return wageConfig.getId();
    }

    @Override
    public void updateWageConfig(WageConfigSaveReqVO updateReqVO) {
        // 校验存在
        validateWageConfigExists(updateReqVO.getId());
        // 更新
        WageConfigDO updateObj = BeanUtils.toBean(updateReqVO, WageConfigDO.class);
        wageConfigMapper.updateById(updateObj);
    }

    @Override
    public void deleteWageConfig(Long id) {
        // 校验存在
        validateWageConfigExists(id);
        // 删除
        wageConfigMapper.deleteById(id);
    }

    private void validateWageConfigExists(Long id) {
        if (wageConfigMapper.selectById(id) == null) {
            throw exception(WAGE_CONFIG_NOT_EXISTS);
        }
    }

    @Override
    public WageConfigDO getWageConfig(Long id) {
        return wageConfigMapper.selectById(id);
    }

    @Override
    public PageResult<WageConfigDO> getWageConfigPage(WageConfigPageReqVO pageReqVO) {
        return wageConfigMapper.selectPage(pageReqVO);
    }

}