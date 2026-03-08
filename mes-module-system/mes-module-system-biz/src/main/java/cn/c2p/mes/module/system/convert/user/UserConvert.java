package cn.c2p.mes.module.system.convert.user;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.c2p.mes.framework.common.util.collection.CollectionUtils;
import cn.c2p.mes.framework.common.util.collection.MapUtils;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.module.system.controller.admin.dept.vo.dept.DeptSimpleRespVO;
import cn.c2p.mes.module.system.controller.admin.dept.vo.post.PostSimpleRespVO;
import cn.c2p.mes.module.system.controller.admin.permission.vo.role.RoleSimpleRespVO;
import cn.c2p.mes.module.system.controller.admin.user.vo.profile.UserProfileRespVO;
import cn.c2p.mes.module.system.controller.admin.user.vo.user.UserRespVO;
import cn.c2p.mes.module.system.controller.admin.user.vo.user.UserSimpleRespVO;
import cn.c2p.mes.module.system.convert.auth.AuthConvert;
import cn.c2p.mes.module.system.dal.dataobject.dept.DeptDO;
import cn.c2p.mes.module.system.dal.dataobject.dept.PostDO;
import cn.c2p.mes.module.system.dal.dataobject.permission.RoleDO;
import cn.c2p.mes.module.system.dal.dataobject.social.SocialUserDO;
import cn.c2p.mes.module.system.dal.dataobject.user.AdminUserDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.c2p.mes.framework.common.pojo.CommonResult.success;
import static cn.c2p.mes.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Mapper
public interface UserConvert {

    UserConvert INSTANCE = Mappers.getMapper(UserConvert.class);

    default List<UserRespVO> convertRoleList(List<UserRespVO> list, Map<Long, List<RoleDO>> roleMap) {


        return CollectionUtils.convertList(list, user -> convertRole(user, roleMap.get(user.getId())));
    }

    default List<UserRespVO> convertList(List<AdminUserDO> list, Map<Long, DeptDO> deptMap) {
        return CollectionUtils.convertList(list, user -> convert(user, deptMap.get(user.getDeptId())));
    }

    default UserRespVO convert(AdminUserDO user, DeptDO dept) {
        UserRespVO userVO = BeanUtils.toBean(user, UserRespVO.class);
        if (dept != null) {
            userVO.setDeptName(dept.getName());
            userVO.setOrgCode(dept.getOrgCode());
        }
        return userVO;
    }

    default UserRespVO convertRole(UserRespVO userVO, List<RoleDO> roleList) {
        if (CollUtil.isNotEmpty(roleList)) {
            // 提取出 id，拼接成 Set<Long>
            Set<Long> idSet = roleList.stream()
                    .map(RoleDO::getId)
                    .collect(Collectors.toSet());

            // 提取出 name，拼接成用逗号分隔的 String
            String nameString = roleList.stream()
                    .map(RoleDO::getName)
                    .collect(Collectors.joining(","));

            userVO.setRoleIds(idSet);
            userVO.setRoleName(nameString);
        }
        return userVO;
    }

    default List<UserSimpleRespVO> convertSimpleList(List<AdminUserDO> list, Map<Long, DeptDO> deptMap) {
        return CollectionUtils.convertList(list, user -> {
            UserSimpleRespVO userVO = BeanUtils.toBean(user, UserSimpleRespVO.class);
            MapUtils.findAndThen(deptMap, user.getDeptId(), dept -> userVO.setDeptName(dept.getName()));
            return userVO;
        });
    }

    default UserProfileRespVO convert(AdminUserDO user, List<RoleDO> userRoles,
                                      DeptDO dept, List<PostDO> posts, List<SocialUserDO> socialUsers) {
        UserProfileRespVO userVO = BeanUtils.toBean(user, UserProfileRespVO.class);
        userVO.setRoles(BeanUtils.toBean(userRoles, RoleSimpleRespVO.class));
        userVO.setDept(BeanUtils.toBean(dept, DeptSimpleRespVO.class));
        userVO.setPosts(BeanUtils.toBean(posts, PostSimpleRespVO.class));
        userVO.setSocialUsers(BeanUtils.toBean(socialUsers, UserProfileRespVO.SocialUser.class));
        return userVO;
    }

}
