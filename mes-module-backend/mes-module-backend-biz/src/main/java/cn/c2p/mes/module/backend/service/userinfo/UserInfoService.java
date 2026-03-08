package cn.c2p.mes.module.backend.service.userinfo;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.backend.controller.admin.userinfo.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.userinfo.UserInfoDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 轻MES-人员信息 Service 接口
 *
 * @author QQ
 */
public interface UserInfoService {

    /**
     * 创建轻MES-人员信息
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createUserInfo(@Valid UserInfoSaveReqVO createReqVO);

    /**
     * 更新轻MES-人员信息
     *
     * @param updateReqVO 更新信息
     */
    void updateUserInfo(@Valid UserInfoSaveReqVO updateReqVO);

    /**
     * 删除轻MES-人员信息
     *
     * @param id 编号
     */
    void deleteUserInfo(Long id);

    /**
     * 获得轻MES-人员信息
     *
     * @param id 编号
     * @return 轻MES-人员信息
     */
    UserInfoDO getUserInfo(Long id);

    /**
     * 获得轻MES-人员信息分页
     *
     * @param pageReqVO 分页查询
     * @return 轻MES-人员信息分页
     */
    PageResult<UserInfoDO> getUserInfoPage(UserInfoPageReqVO pageReqVO);

    /**
     * 根据 openId 获取用户信息
     *
     * @param openId 小程序 openId
     * @return 用户信息，不存在返回 null
     */
    UserInfoDO getUserInfoByOpenId(String openId);

}