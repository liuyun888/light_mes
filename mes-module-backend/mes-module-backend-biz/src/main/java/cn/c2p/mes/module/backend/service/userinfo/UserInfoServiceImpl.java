package cn.c2p.mes.module.backend.service.userinfo;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.c2p.mes.module.backend.controller.admin.userinfo.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.userinfo.UserInfoDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.backend.dal.mysql.userinfo.UserInfoMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 轻MES-人员信息 Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class UserInfoServiceImpl implements UserInfoService {

    @Resource
    private UserInfoMapper userInfoMapper;

    @Override
    public Long createUserInfo(UserInfoSaveReqVO createReqVO) {
        // 插入
        UserInfoDO userInfo = BeanUtils.toBean(createReqVO, UserInfoDO.class);
        userInfoMapper.insert(userInfo);
        // 返回
        return userInfo.getId();
    }

    @Override
    public void updateUserInfo(UserInfoSaveReqVO updateReqVO) {
        // 校验存在
        validateUserInfoExists(updateReqVO.getId());
        // 更新（显式设置 deptId/contractUrl/contractNo 等，确保前端编辑能保存）
        UserInfoDO updateObj = BeanUtils.toBean(updateReqVO, UserInfoDO.class);
        updateObj.setDeptId(updateReqVO.getDeptId());
        updateObj.setContractUrl(updateReqVO.getContractUrl());
        updateObj.setContractNo(updateReqVO.getContractNo());
        userInfoMapper.updateById(updateObj);
    }

    @Override
    public void deleteUserInfo(Long id) {
        // 校验存在
        validateUserInfoExists(id);
        // 删除
        userInfoMapper.deleteById(id);
    }

    private void validateUserInfoExists(Long id) {
        if (userInfoMapper.selectById(id) == null) {
            throw exception(USER_INFO_NOT_EXISTS);
        }
    }

    @Override
    public UserInfoDO getUserInfo(Long id) {
        return userInfoMapper.selectById(id);
    }

    @Override
    public PageResult<UserInfoDO> getUserInfoPage(UserInfoPageReqVO pageReqVO) {
        return userInfoMapper.selectPage(pageReqVO);
    }

    @Override
    public UserInfoDO getUserInfoByOpenId(String openId) {
        return userInfoMapper.selectByOpenId(openId);
    }

}