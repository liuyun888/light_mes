package cn.c2p.mes.module.backend.dal.mysql.adminuserdept;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.backend.dal.dataobject.adminuserdept.AdminUserDeptDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.backend.controller.admin.adminuserdept.vo.*;

/**
 * 用户部门关系 Mapper
 *
 * @author QQ
 */
@Mapper
public interface AdminUserDeptMapper extends BaseMapperX<AdminUserDeptDO> {

    default PageResult<AdminUserDeptDO> selectPage(AdminUserDeptPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<AdminUserDeptDO>()
                .eqIfPresent(AdminUserDeptDO::getUserId, reqVO.getUserId())
                .eqIfPresent(AdminUserDeptDO::getDeptId, reqVO.getDeptId())
                .betweenIfPresent(AdminUserDeptDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(AdminUserDeptDO::getId));
    }

}