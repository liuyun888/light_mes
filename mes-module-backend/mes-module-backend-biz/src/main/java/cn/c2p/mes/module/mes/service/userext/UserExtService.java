package cn.c2p.mes.module.mes.service.userext;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.mes.controller.admin.userext.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.userext.UserExtDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * MES用户扩展信息（虚拟用户/权限覆盖） Service 接口
 *
 * @author QQ
 */
public interface UserExtService {

    /**
     * 创建MES用户扩展信息（虚拟用户/权限覆盖）
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createUserExt(@Valid UserExtSaveReqVO createReqVO);

    /**
     * 更新MES用户扩展信息（虚拟用户/权限覆盖）
     *
     * @param updateReqVO 更新信息
     */
    void updateUserExt(@Valid UserExtSaveReqVO updateReqVO);

    /**
     * 删除MES用户扩展信息（虚拟用户/权限覆盖）
     *
     * @param id 编号
     */
    void deleteUserExt(Long id);

    /**
     * 获得MES用户扩展信息（虚拟用户/权限覆盖）
     *
     * @param id 编号
     * @return MES用户扩展信息（虚拟用户/权限覆盖）
     */
    UserExtDO getUserExt(Long id);

    /**
     * 获得MES用户扩展信息（虚拟用户/权限覆盖）分页
     *
     * @param pageReqVO 分页查询
     * @return MES用户扩展信息（虚拟用户/权限覆盖）分页
     */
    PageResult<UserExtDO> getUserExtPage(UserExtPageReqVO pageReqVO);

}