package cn.c2p.mes.module.mes.dal.mysql.userext;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.userext.UserExtDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.mes.controller.admin.userext.vo.*;

/**
 * MES用户扩展信息（虚拟用户/权限覆盖） Mapper
 *
 * @author QQ
 */
@Mapper
public interface UserExtMapper extends BaseMapperX<UserExtDO> {

    default UserExtDO selectByUserId(Long userId) {
        if (userId == null) {
            return null;
        }
        return selectOne(UserExtDO::getUserId, userId);
    }

    default PageResult<UserExtDO> selectPage(UserExtPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<UserExtDO>()
                .eqIfPresent(UserExtDO::getUserId, reqVO.getUserId())
                .eqIfPresent(UserExtDO::getIsVirtual, reqVO.getIsVirtual())
                .eqIfPresent(UserExtDO::getAppPermissions, reqVO.getAppPermissions())
                .eqIfPresent(UserExtDO::getWebPermissions, reqVO.getWebPermissions())
                .betweenIfPresent(UserExtDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(UserExtDO::getId));
    }

}