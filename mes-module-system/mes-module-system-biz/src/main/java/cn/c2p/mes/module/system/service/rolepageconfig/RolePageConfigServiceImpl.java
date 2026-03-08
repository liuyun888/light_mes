package cn.c2p.mes.module.system.service.rolepageconfig;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import cn.c2p.mes.module.system.controller.admin.rolepageconfig.vo.*;
import cn.c2p.mes.module.system.dal.dataobject.rolepageconfig.RolePageConfigDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.system.dal.mysql.rolepageconfig.RolePageConfigMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.system.enums.ErrorCodeConstants.*;

/**
 * 角色页面配置 Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class RolePageConfigServiceImpl implements RolePageConfigService {

    @Resource
    private RolePageConfigMapper rolePageConfigMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createRolePageConfig(RolePageConfigSaveReqVO createReqVO) {
        // 校验角色ID和页面路由的唯一性
        validateRolePageConfigUnique(createReqVO.getRoleId(), createReqVO.getPageRoute(), null);

        // 插入配置
        RolePageConfigDO rolePageConfig = BeanUtils.toBean(createReqVO, RolePageConfigDO.class);
        rolePageConfig.setId(null);
        rolePageConfigMapper.insert(rolePageConfig);

        // 返回配置ID
        return rolePageConfig.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRolePageConfig(RolePageConfigSaveReqVO updateReqVO) {
        // 校验配置是否存在
        validateRolePageConfigExists(updateReqVO.getId());

        // 校验角色ID和页面路由的唯一性(排除当前记录)
        validateRolePageConfigUnique(updateReqVO.getRoleId(), updateReqVO.getPageRoute(), updateReqVO.getId());

        // 更新配置
        RolePageConfigDO updateObj = BeanUtils.toBean(updateReqVO, RolePageConfigDO.class);
        rolePageConfigMapper.updateById(updateObj);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRolePageConfig(Long id) {
        // 校验配置是否存在
        validateRolePageConfigExists(id);

        // 删除配置
        rolePageConfigMapper.deleteById(id);
    }

    @Override
    public RolePageConfigDO getRolePageConfig(Long id) {
        return rolePageConfigMapper.selectById(id);
    }

    @Override
    public PageResult<RolePageConfigDO> getRolePageConfigPage(RolePageConfigPageReqVO pageReqVO) {
        return rolePageConfigMapper.selectPage(pageReqVO);
    }

    @Override
    public RolePageConfigDO getByRoleIdAndPageRoute(Long roleId, String pageRoute) {
        return rolePageConfigMapper.selectByRoleIdAndPageRoute(roleId, pageRoute);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveOrUpdate(RolePageConfigSaveReqVO saveReqVO) {
        // 查询是否已存在该角色在该页面的配置
        RolePageConfigDO existingConfig = rolePageConfigMapper.selectByRoleIdAndPageRoute(
                saveReqVO.getRoleId(), saveReqVO.getPageRoute());

        if (existingConfig != null) {
            // 存在则更新,将查询到的ID设置到请求对象中
            saveReqVO.setId(existingConfig.getId());
            updateRolePageConfig(saveReqVO);
            return existingConfig.getId();
        } else {

            if (null != saveReqVO.getId()) {
                rolePageConfigMapper.deleteById(saveReqVO.getId());
            }
            // 不存在则创建
            return createRolePageConfig(saveReqVO);
        }
    }

    /**
     * 校验配置是否存在
     *
     * @param id 配置ID
     */
    private void validateRolePageConfigExists(Long id) {
        if (rolePageConfigMapper.selectById(id) == null) {
            throw exception(ROLE_PAGE_CONFIG_NOT_EXISTS);
        }
    }

    /**
     * 校验角色ID和页面路由的唯一性
     * 确保一个角色在同一个页面只能有一套配置
     *
     * @param roleId    角色ID
     * @param pageRoute 页面路由
     * @param excludeId 需要排除的配置ID(更新时使用,创建时传null)
     */
    private void validateRolePageConfigUnique(Long roleId, String pageRoute, Long excludeId) {
        Long count = rolePageConfigMapper.selectCountByRoleIdAndPageRoute(roleId, pageRoute, excludeId);
        if (count > 0) {
            throw exception(ROLE_PAGE_CONFIG_ALREADY_EXISTS);
        }
    }

}