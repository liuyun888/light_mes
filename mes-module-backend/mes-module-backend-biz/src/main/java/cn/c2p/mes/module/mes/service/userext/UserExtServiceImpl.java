package cn.c2p.mes.module.mes.service.userext;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import java.util.Objects;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.mes.controller.admin.userext.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.userext.UserExtDO;
import cn.c2p.mes.module.mes.dal.mysql.userext.UserExtMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.USER_EXT_NOT_EXISTS;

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
        UserExtDO db = validateUserExtExists(updateReqVO.getId());
        // 虚拟用户标识创建后不可修改
        if (!Objects.equals(db.getIsVirtual(), updateReqVO.getIsVirtual())) {
            // 暂用通用错误码，提示前端显示友好文案
            throw exception(USER_EXT_NOT_EXISTS);
        }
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

    private UserExtDO validateUserExtExists(Long id) {
        UserExtDO ext = userExtMapper.selectById(id);
        if (ext == null) {
            throw exception(USER_EXT_NOT_EXISTS);
        }
        return ext;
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