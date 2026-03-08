package cn.c2p.mes.module.system.dal.mysql.usersdetail;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.system.dal.dataobject.usersdetail.UsersDetailDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.system.controller.admin.usersdetail.vo.*;

/**
 * 保服管理员 Mapper
 *
 * @author QQ
 */
@Mapper
public interface UsersDetailMapper extends BaseMapperX<UsersDetailDO> {

    default PageResult<UsersDetailDO> selectPage(UsersDetailPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<UsersDetailDO>()
                .eqIfPresent(UsersDetailDO::getAid, reqVO.getAid())
                .eqIfPresent(UsersDetailDO::getBid, reqVO.getBid())
                .eqIfPresent(UsersDetailDO::getUn, reqVO.getUn())
                .eqIfPresent(UsersDetailDO::getPwd, reqVO.getPwd())
                .eqIfPresent(UsersDetailDO::getIp, reqVO.getIp())
                .betweenIfPresent(UsersDetailDO::getLogintime, reqVO.getLogintime())
                .eqIfPresent(UsersDetailDO::getStatus, reqVO.getStatus())
                .eqIfPresent(UsersDetailDO::getRemark, reqVO.getRemark())
                .eqIfPresent(UsersDetailDO::getAuthType, reqVO.getAuthType())
                .eqIfPresent(UsersDetailDO::getAuthData, reqVO.getAuthData())
                .eqIfPresent(UsersDetailDO::getWxauthData, reqVO.getWxauthData())
                .eqIfPresent(UsersDetailDO::getNoticeAuthData, reqVO.getNoticeAuthData())
                .eqIfPresent(UsersDetailDO::getIsadmin, reqVO.getIsadmin())
                .eqIfPresent(UsersDetailDO::getHexiaoAuthData, reqVO.getHexiaoAuthData())
                .eqIfPresent(UsersDetailDO::getMdid, reqVO.getMdid())
                .eqIfPresent(UsersDetailDO::getTmplOrderconfirm, reqVO.getTmplOrderconfirm())
                .eqIfPresent(UsersDetailDO::getTmplOrderpay, reqVO.getTmplOrderpay())
                .eqIfPresent(UsersDetailDO::getTmplOrdershouhuo, reqVO.getTmplOrdershouhuo())
                .eqIfPresent(UsersDetailDO::getTmplOrdertui, reqVO.getTmplOrdertui())
                .eqIfPresent(UsersDetailDO::getTmplRecharge, reqVO.getTmplRecharge())
                .eqIfPresent(UsersDetailDO::getTmplWithdraw, reqVO.getTmplWithdraw())
                .eqIfPresent(UsersDetailDO::getTmplFormsub, reqVO.getTmplFormsub())
                .eqIfPresent(UsersDetailDO::getTmplKehuzixun, reqVO.getTmplKehuzixun())
                .eqIfPresent(UsersDetailDO::getTmplRestaurantBooking, reqVO.getTmplRestaurantBooking())
                .eqIfPresent(UsersDetailDO::getShowtj, reqVO.getShowtj())
                .eqIfPresent(UsersDetailDO::getMid, reqVO.getMid())
                .eqIfPresent(UsersDetailDO::getRandomStr, reqVO.getRandomStr())
                .eqIfPresent(UsersDetailDO::getTmplUplv, reqVO.getTmplUplv())
                .eqIfPresent(UsersDetailDO::getGroupid, reqVO.getGroupid())
                .eqIfPresent(UsersDetailDO::getAddid, reqVO.getAddid())
                .eqIfPresent(UsersDetailDO::getOrgId, reqVO.getOrgId())
                .likeIfPresent(UsersDetailDO::getNickname, reqVO.getNickname())
                .likeIfPresent(UsersDetailDO::getUsername, reqVO.getUsername())
                .eqIfPresent(UsersDetailDO::getIsNotused, reqVO.getIsNotused())
                .eqIfPresent(UsersDetailDO::getSessionId, reqVO.getSessionId())
                .eqIfPresent(UsersDetailDO::getChangePassword, reqVO.getChangePassword())
                .eqIfPresent(UsersDetailDO::getIdCard, reqVO.getIdCard())
                .eqIfPresent(UsersDetailDO::getMobileNumber, reqVO.getMobileNumber())
                .eqIfPresent(UsersDetailDO::getIsLeader, reqVO.getIsLeader())
                .eqIfPresent(UsersDetailDO::getIsConfirm, reqVO.getIsConfirm())
                .eqIfPresent(UsersDetailDO::getConfirmAdmin, reqVO.getConfirmAdmin())
                .betweenIfPresent(UsersDetailDO::getConfirmTime, reqVO.getConfirmTime())
                .betweenIfPresent(UsersDetailDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(UsersDetailDO::getId));
    }

}