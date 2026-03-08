package cn.c2p.mes.module.system.dal.mysql.rolepageconfig;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.system.dal.dataobject.rolepageconfig.RolePageConfigDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.system.controller.admin.rolepageconfig.vo.*;

/**
 * 角色页面配置 Mapper
 *
 * @author QQ
 */
@Mapper
public interface RolePageConfigMapper extends BaseMapperX<RolePageConfigDO> {

    /**
     * 分页查询角色页面配置
     */
    default PageResult<RolePageConfigDO> selectPage(RolePageConfigPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<RolePageConfigDO>()
                .eqIfPresent(RolePageConfigDO::getRoleId, reqVO.getRoleId())
                .likeIfPresent(RolePageConfigDO::getPageRoute, reqVO.getPageRoute())
                .betweenIfPresent(RolePageConfigDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(RolePageConfigDO::getId));
    }

    /**
     * 根据角色ID和页面路由查询唯一配置
     * 这是前端根据角色和路由获取配置的核心方法
     *
     * @param roleId 角色ID
     * @param pageRoute 页面路由
     * @return 角色页面配置
     */
    default RolePageConfigDO selectByRoleIdAndPageRoute(Long roleId, String pageRoute) {
        return selectOne(RolePageConfigDO::getRoleId, roleId,
                RolePageConfigDO::getPageRoute, pageRoute);
    }

    /**
     * 查询指定角色ID和页面路由的配置数量(排除指定ID)
     * 用于创建和更新时的唯一性校验
     *
     * @param roleId 角色ID
     * @param pageRoute 页面路由
     * @param excludeId 需要排除的配置ID(更新时使用,创建时传null)
     * @return 符合条件的配置数量
     */
    default Long selectCountByRoleIdAndPageRoute(Long roleId, String pageRoute, Long excludeId) {
        return selectCount(new LambdaQueryWrapperX<RolePageConfigDO>()
                .eq(RolePageConfigDO::getRoleId, roleId)
                .eq(RolePageConfigDO::getPageRoute, pageRoute)
                .neIfPresent(RolePageConfigDO::getId, excludeId));
    }

}