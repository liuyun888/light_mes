package cn.c2p.mes.module.backend.service.adminusergroup;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.backend.controller.admin.adminusergroup.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.adminusergroup.AdminUserGroupDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 保服管理员分组 Service 接口
 *
 * @author QQ
 */
public interface AdminUserGroupService {

    /**
     * 创建保服管理员分组
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Integer createAdminUserGroup(@Valid AdminUserGroupSaveReqVO createReqVO);

    /**
     * 更新保服管理员分组
     *
     * @param updateReqVO 更新信息
     */
    void updateAdminUserGroup(@Valid AdminUserGroupSaveReqVO updateReqVO);

    /**
     * 删除保服管理员分组
     *
     * @param id 编号
     */
    void deleteAdminUserGroup(Integer id);

    /**
     * 获得保服管理员分组
     *
     * @param id 编号
     * @return 保服管理员分组
     */
    AdminUserGroupDO getAdminUserGroup(Integer id);

    /**
     * 获得保服管理员分组分页
     *
     * @param pageReqVO 分页查询
     * @return 保服管理员分组分页
     */
    PageResult<AdminUserGroupDO> getAdminUserGroupPage(AdminUserGroupPageReqVO pageReqVO);

}