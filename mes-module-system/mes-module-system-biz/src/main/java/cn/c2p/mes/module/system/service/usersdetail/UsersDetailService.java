package cn.c2p.mes.module.system.service.usersdetail;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.system.controller.admin.usersdetail.vo.*;
import cn.c2p.mes.module.system.dal.dataobject.usersdetail.UsersDetailDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 保服管理员 Service 接口
 *
 * @author QQ
 */
public interface UsersDetailService {

    /**
     * 创建保服管理员
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createUsersDetail(@Valid UsersDetailSaveReqVO createReqVO);

    /**
     * 更新保服管理员
     *
     * @param updateReqVO 更新信息
     */
    void updateUsersDetail(@Valid UsersDetailSaveReqVO updateReqVO);

    /**
     * 删除保服管理员
     *
     * @param id 编号
     */
    void deleteUsersDetail(Long id);

    /**
     * 获得保服管理员
     *
     * @param id 编号
     * @return 保服管理员
     */
    UsersDetailDO getUsersDetail(Long id);

    /**
     * 获得保服管理员分页
     *
     * @param pageReqVO 分页查询
     * @return 保服管理员分页
     */
    PageResult<UsersDetailDO> getUsersDetailPage(UsersDetailPageReqVO pageReqVO);

    void updateUserDetail(Long id, UsersDetailSaveReqVO usersDetailSaveReqVO);
}