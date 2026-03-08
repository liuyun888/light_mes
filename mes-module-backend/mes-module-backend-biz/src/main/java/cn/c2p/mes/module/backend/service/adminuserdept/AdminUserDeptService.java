package cn.c2p.mes.module.backend.service.adminuserdept;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.backend.controller.admin.adminuserdept.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.adminuserdept.AdminUserDeptDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 用户部门关系 Service 接口
 *
 * @author QQ
 */
public interface AdminUserDeptService {

    /**
     * 创建用户部门关系
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Integer createAdminUserDept(@Valid AdminUserDeptSaveReqVO createReqVO);

    /**
     * 更新用户部门关系
     *
     * @param updateReqVO 更新信息
     */
    void updateAdminUserDept(@Valid AdminUserDeptSaveReqVO updateReqVO);

    /**
     * 删除用户部门关系
     *
     * @param id 编号
     */
    void deleteAdminUserDept(Integer id);

    /**
     * 获得用户部门关系
     *
     * @param id 编号
     * @return 用户部门关系
     */
    AdminUserDeptDO getAdminUserDept(Integer id);

    /**
     * 获得用户部门关系分页
     *
     * @param pageReqVO 分页查询
     * @return 用户部门关系分页
     */
    PageResult<AdminUserDeptDO> getAdminUserDeptPage(AdminUserDeptPageReqVO pageReqVO);

}