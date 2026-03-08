package cn.c2p.mes.module.backend.service.adminuploadgroup;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.backend.controller.admin.adminuploadgroup.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.adminuploadgroup.AdminUploadGroupDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 文件上传分组 Service 接口
 *
 * @author QQ
 */
public interface AdminUploadGroupService {

    /**
     * 创建文件上传分组
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Integer createAdminUploadGroup(@Valid AdminUploadGroupSaveReqVO createReqVO);

    /**
     * 更新文件上传分组
     *
     * @param updateReqVO 更新信息
     */
    void updateAdminUploadGroup(@Valid AdminUploadGroupSaveReqVO updateReqVO);

    /**
     * 删除文件上传分组
     *
     * @param id 编号
     */
    void deleteAdminUploadGroup(Integer id);

    /**
     * 获得文件上传分组
     *
     * @param id 编号
     * @return 文件上传分组
     */
    AdminUploadGroupDO getAdminUploadGroup(Integer id);

    /**
     * 获得文件上传分组分页
     *
     * @param pageReqVO 分页查询
     * @return 文件上传分组分页
     */
    PageResult<AdminUploadGroupDO> getAdminUploadGroupPage(AdminUploadGroupPageReqVO pageReqVO);

    void validateGroupExists(Integer gid);
}