package cn.c2p.mes.module.backend.service.adminuserdept;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.c2p.mes.module.backend.controller.admin.adminuserdept.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.adminuserdept.AdminUserDeptDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.backend.dal.mysql.adminuserdept.AdminUserDeptMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 用户部门关系 Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class AdminUserDeptServiceImpl implements AdminUserDeptService {

    @Resource
    private AdminUserDeptMapper adminUserDeptMapper;

    @Override
    public Integer createAdminUserDept(AdminUserDeptSaveReqVO createReqVO) {
        // 插入
        AdminUserDeptDO adminUserDept = BeanUtils.toBean(createReqVO, AdminUserDeptDO.class);
        adminUserDeptMapper.insert(adminUserDept);
        // 返回
        return adminUserDept.getId();
    }

    @Override
    public void updateAdminUserDept(AdminUserDeptSaveReqVO updateReqVO) {
        // 校验存在
        validateAdminUserDeptExists(updateReqVO.getId());
        // 更新
        AdminUserDeptDO updateObj = BeanUtils.toBean(updateReqVO, AdminUserDeptDO.class);
        adminUserDeptMapper.updateById(updateObj);
    }

    @Override
    public void deleteAdminUserDept(Integer id) {
        // 校验存在
        validateAdminUserDeptExists(id);
        // 删除
        adminUserDeptMapper.deleteById(id);
    }

    private void validateAdminUserDeptExists(Integer id) {
        if (adminUserDeptMapper.selectById(id) == null) {
            throw exception(ADMIN_USER_DEPT_NOT_EXISTS);
        }
    }

    @Override
    public AdminUserDeptDO getAdminUserDept(Integer id) {
        return adminUserDeptMapper.selectById(id);
    }

    @Override
    public PageResult<AdminUserDeptDO> getAdminUserDeptPage(AdminUserDeptPageReqVO pageReqVO) {
        return adminUserDeptMapper.selectPage(pageReqVO);
    }

}