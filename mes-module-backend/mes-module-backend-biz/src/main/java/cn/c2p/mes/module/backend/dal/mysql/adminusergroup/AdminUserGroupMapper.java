package cn.c2p.mes.module.backend.dal.mysql.adminusergroup;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.backend.dal.dataobject.adminusergroup.AdminUserGroupDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.backend.controller.admin.adminusergroup.vo.*;

/**
 * 保服管理员分组 Mapper
 *
 * @author QQ
 */
@Mapper
public interface AdminUserGroupMapper extends BaseMapperX<AdminUserGroupDO> {

    default PageResult<AdminUserGroupDO> selectPage(AdminUserGroupPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<AdminUserGroupDO>()
                .likeIfPresent(AdminUserGroupDO::getName, reqVO.getName())
                .orderByDesc(AdminUserGroupDO::getId));
    }

}