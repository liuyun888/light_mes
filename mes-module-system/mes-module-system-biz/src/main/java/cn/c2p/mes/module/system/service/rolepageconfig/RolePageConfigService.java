package cn.c2p.mes.module.system.service.rolepageconfig;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.system.controller.admin.rolepageconfig.vo.*;
import cn.c2p.mes.module.system.dal.dataobject.rolepageconfig.RolePageConfigDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 角色页面配置 Service 接口
 *
 * @author QQ
 */
public interface RolePageConfigService {

    /**
     * 创建角色页面配置
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createRolePageConfig(@Valid RolePageConfigSaveReqVO createReqVO);

    /**
     * 更新角色页面配置
     *
     * @param updateReqVO 更新信息
     */
    void updateRolePageConfig(@Valid RolePageConfigSaveReqVO updateReqVO);

    /**
     * 删除角色页面配置
     *
     * @param id 编号
     */
    void deleteRolePageConfig(Long id);

    /**
     * 获得角色页面配置
     *
     * @param id 编号
     * @return 角色页面配置
     */
    RolePageConfigDO getRolePageConfig(Long id);

    /**
     * 获得角色页面配置分页
     *
     * @param pageReqVO 分页查询
     * @return 角色页面配置分页
     */
    PageResult<RolePageConfigDO> getRolePageConfigPage(RolePageConfigPageReqVO pageReqVO);

    /**
     * 根据角色ID和页面路由获取配置
     * 这是前端获取页面渲染配置的核心接口
     *
     * @param roleId 角色ID
     * @param pageRoute 页面路由
     * @return 角色页面配置,不存在时返回null
     */
    RolePageConfigDO getByRoleIdAndPageRoute(Long roleId, String pageRoute);

    /**
     * 保存或更新角色页面配置
     * 如果该角色在该页面已有配置则更新,否则创建新配置
     * 这是一个便捷方法,前端可以直接调用而不用判断是创建还是更新
     *
     * @param saveReqVO 保存信息
     * @return 配置ID
     */
    Long saveOrUpdate(@Valid RolePageConfigSaveReqVO saveReqVO);
}