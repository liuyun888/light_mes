package cn.c2p.mes.module.backend.service.adminuploadgroup;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.c2p.mes.module.backend.controller.admin.adminuploadgroup.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.adminuploadgroup.AdminUploadGroupDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.backend.dal.mysql.adminuploadgroup.AdminUploadGroupMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 文件上传分组 Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class AdminUploadGroupServiceImpl implements AdminUploadGroupService {

    @Resource
    private AdminUploadGroupMapper adminUploadGroupMapper;

    @Override
    public Integer createAdminUploadGroup(AdminUploadGroupSaveReqVO createReqVO) {
        // 插入
        AdminUploadGroupDO adminUploadGroup = BeanUtils.toBean(createReqVO, AdminUploadGroupDO.class);
        adminUploadGroupMapper.insert(adminUploadGroup);
        // 返回
        return adminUploadGroup.getId();
    }

    @Override
    public void updateAdminUploadGroup(AdminUploadGroupSaveReqVO updateReqVO) {
        // 校验存在
        validateAdminUploadGroupExists(updateReqVO.getId());
        // 更新
        AdminUploadGroupDO updateObj = BeanUtils.toBean(updateReqVO, AdminUploadGroupDO.class);
        adminUploadGroupMapper.updateById(updateObj);
    }

    @Override
    public void deleteAdminUploadGroup(Integer id) {
        // 校验存在
        validateAdminUploadGroupExists(id);
        // 删除
        adminUploadGroupMapper.deleteById(id);
    }

    private void validateAdminUploadGroupExists(Integer id) {
        if (adminUploadGroupMapper.selectById(id) == null) {
            throw exception(ADMIN_UPLOAD_GROUP_NOT_EXISTS);
        }
    }

    @Override
    public AdminUploadGroupDO getAdminUploadGroup(Integer id) {
        return adminUploadGroupMapper.selectById(id);
    }

    @Override
    public PageResult<AdminUploadGroupDO> getAdminUploadGroupPage(AdminUploadGroupPageReqVO pageReqVO) {
        return adminUploadGroupMapper.selectPage(pageReqVO);
    }

    @Override
    public void validateGroupExists(Integer gid) {
        validateAdminUploadGroupExists(gid);
    }
}