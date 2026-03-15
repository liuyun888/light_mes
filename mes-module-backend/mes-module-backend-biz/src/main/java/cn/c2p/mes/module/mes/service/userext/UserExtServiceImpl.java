package cn.c2p.mes.module.mes.service.userext;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.c2p.mes.module.mes.controller.admin.userext.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.userext.UserExtDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.mes.dal.mysql.userext.UserExtMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * MES用户扩展信息（虚拟用户/权限覆盖） Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class UserExtServiceImpl implements UserExtService {

    @Resource
    private UserExtMapper userExtMapper;

    @Override
    public Long createUserExt(UserExtSaveReqVO createReqVO) {
        // 插入
        UserExtDO userExt = BeanUtils.toBean(createReqVO, UserExtDO.class);
        userExtMapper.insert(userExt);
        // 返回
        return userExt.getId();
    }

    @Override
    public void updateUserExt(UserExtSaveReqVO updateReqVO) {
        // 校验存在
        validateUserExtExists(updateReqVO.getId());
        // 更新
        UserExtDO updateObj = BeanUtils.toBean(updateReqVO, UserExtDO.class);
        userExtMapper.updateById(updateObj);
    }

    @Override
    public void deleteUserExt(Long id) {
        // 校验存在
        validateUserExtExists(id);
        // 删除
        userExtMapper.deleteById(id);
    }

    private void validateUserExtExists(Long id) {
        if (userExtMapper.selectById(id) == null) {
            throw exception(USER_EXT_NOT_EXISTS);
        }
    }

    @Override
    public UserExtDO getUserExt(Long id) {
        return userExtMapper.selectById(id);
    }

    @Override
    public PageResult<UserExtDO> getUserExtPage(UserExtPageReqVO pageReqVO) {
        return userExtMapper.selectPage(pageReqVO);
    }

}