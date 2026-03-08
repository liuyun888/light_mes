package cn.c2p.mes.module.system.dal.mysql.user;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.module.system.controller.admin.user.vo.user.UserPageReqVO;
import cn.c2p.mes.module.system.controller.admin.user.vo.user.UserRespVO;
import cn.c2p.mes.module.system.dal.dataobject.user.AdminUserDO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Mapper
public interface AdminUserMapper extends BaseMapperX<AdminUserDO> {

    default AdminUserDO selectByUsername(String username) {
        return selectOne(new LambdaQueryWrapper<AdminUserDO>().eq(AdminUserDO::getUsername, username).last("limit 1"));
    }

    default AdminUserDO selectByEmail(String email) {
        return selectOne(AdminUserDO::getEmail, email);
    }

    default AdminUserDO selectByMobile(String mobile) {
        return selectOne(AdminUserDO::getMobile, mobile);
    }

    default PageResult<AdminUserDO> selectPage(UserPageReqVO reqVO, Collection<Long> deptIds) {
        LambdaQueryWrapperX<AdminUserDO> queryWrapper = new LambdaQueryWrapperX<AdminUserDO>()
                .likeIfPresent(AdminUserDO::getUsername, reqVO.getUsername())
                .likeIfPresent(AdminUserDO::getMobile, reqVO.getMobile())
                .likeIfPresent(AdminUserDO::getRealName, reqVO.getRealName())
                .eqIfPresent(AdminUserDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(AdminUserDO::getCreateTime, reqVO.getCreateTime())
                .inIfPresent(AdminUserDO::getDeptId, deptIds);

        // 添加角色ID筛选条件，仅当roleId不为空时应用
        if (reqVO.getRoleId() != null) {
            queryWrapper.exists("SELECT 1 FROM system_user_role ur WHERE ur.user_id = system_users.id AND ur.role_id = " + reqVO.getRoleId());
        }
        return selectPage(reqVO, queryWrapper.orderByDesc(AdminUserDO::getId));
    }

    default List<AdminUserDO> selectListByNickname(String nickname) {
        return selectList(new LambdaQueryWrapperX<AdminUserDO>().like(AdminUserDO::getNickname, nickname));
    }

    default List<AdminUserDO> selectListByStatus(Integer status) {
        return selectList(AdminUserDO::getStatus, status);
    }

    default List<AdminUserDO> selectListByDeptIds(Collection<Long> deptIds) {
        return selectList(AdminUserDO::getDeptId, deptIds);
    }

    IPage<UserRespVO> selectUserPage(Page<UserRespVO> page, @Param("pageReqVO") UserPageReqVO pageReqVO);

    @Delete("update system_users SET deleted = 1 WHERE is_test = 1 and deleted = 0 and create_time < #{createTime} LIMIT #{limit}")
    int deleteByCreateTimeLt(@Param("createTime") LocalDateTime createTime, @Param("limit") Integer limit);
}
