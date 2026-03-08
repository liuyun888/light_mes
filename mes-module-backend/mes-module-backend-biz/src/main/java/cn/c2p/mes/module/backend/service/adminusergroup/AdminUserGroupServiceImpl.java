package cn.c2p.mes.module.backend.service.adminusergroup;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.c2p.mes.module.backend.controller.admin.adminusergroup.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.adminusergroup.AdminUserGroupDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.backend.dal.mysql.adminusergroup.AdminUserGroupMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 保服管理员分组 Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class AdminUserGroupServiceImpl implements AdminUserGroupService {

    @Resource
    private AdminUserGroupMapper adminUserGroupMapper;

    @Override
    public Integer createAdminUserGroup(AdminUserGroupSaveReqVO createReqVO) {
        // 插入
        AdminUserGroupDO adminUserGroup = BeanUtils.toBean(createReqVO, AdminUserGroupDO.class);
        adminUserGroupMapper.insert(adminUserGroup);
        // 返回
        return adminUserGroup.getId();
    }

    @Override
    public void updateAdminUserGroup(AdminUserGroupSaveReqVO updateReqVO) {
        // 校验存在
        validateAdminUserGroupExists(updateReqVO.getId());
        // 更新
        AdminUserGroupDO updateObj = BeanUtils.toBean(updateReqVO, AdminUserGroupDO.class);
        adminUserGroupMapper.updateById(updateObj);
    }

    @Override
    public void deleteAdminUserGroup(Integer id) {
        // 校验存在
        validateAdminUserGroupExists(id);
        // 删除
        adminUserGroupMapper.deleteById(id);
    }

    private void validateAdminUserGroupExists(Integer id) {
        if (adminUserGroupMapper.selectById(id) == null) {
            throw exception(ADMIN_USER_GROUP_NOT_EXISTS);
        }
    }

    @Override
    public AdminUserGroupDO getAdminUserGroup(Integer id) {
        return adminUserGroupMapper.selectById(id);
    }

    @Override
    public PageResult<AdminUserGroupDO> getAdminUserGroupPage(AdminUserGroupPageReqVO pageReqVO) {
        return adminUserGroupMapper.selectPage(pageReqVO);
    }

}