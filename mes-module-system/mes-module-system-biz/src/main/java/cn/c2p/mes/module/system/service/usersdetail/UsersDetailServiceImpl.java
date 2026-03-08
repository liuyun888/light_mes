package cn.c2p.mes.module.system.service.usersdetail;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.c2p.mes.module.system.controller.admin.usersdetail.vo.*;
import cn.c2p.mes.module.system.dal.dataobject.usersdetail.UsersDetailDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.system.dal.mysql.usersdetail.UsersDetailMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.system.enums.ErrorCodeConstants.*;

/**
 * 保服管理员 Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class UsersDetailServiceImpl implements UsersDetailService {

    @Resource
    private UsersDetailMapper usersDetailMapper;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long createUsersDetail(UsersDetailSaveReqVO createReqVO) {
        // 插入
        UsersDetailDO usersDetail = BeanUtils.toBean(createReqVO, UsersDetailDO.class);
        usersDetailMapper.insert(usersDetail);
        // 返回
        return usersDetail.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateUsersDetail(UsersDetailSaveReqVO updateReqVO) {
        // 校验存在
        validateUsersDetailExists(updateReqVO.getId());
        // 更新
        UsersDetailDO updateObj = BeanUtils.toBean(updateReqVO, UsersDetailDO.class);
        usersDetailMapper.updateById(updateObj);
    }

    @Override
    public void deleteUsersDetail(Long id) {
        // 校验存在
        validateUsersDetailExists(id);
        // 删除
        usersDetailMapper.deleteById(id);
    }

    private void validateUsersDetailExists(Long id) {
        if (usersDetailMapper.selectById(id) == null) {
            throw exception(USERS_DETAIL_NOT_EXISTS);
        }
    }

    @Override
    public UsersDetailDO getUsersDetail(Long id) {
        return usersDetailMapper.selectById(id);
    }

    @Override
    public PageResult<UsersDetailDO> getUsersDetailPage(UsersDetailPageReqVO pageReqVO) {
        return usersDetailMapper.selectPage(pageReqVO);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateUserDetail(Long id, UsersDetailSaveReqVO updateReqVO) {
         // 校验存在
        validateUsersDetailExists(id);
        // 更新
        UsersDetailDO updateObj = BeanUtils.toBean(updateReqVO, UsersDetailDO.class);
        usersDetailMapper.updateById(updateObj);
    }

}