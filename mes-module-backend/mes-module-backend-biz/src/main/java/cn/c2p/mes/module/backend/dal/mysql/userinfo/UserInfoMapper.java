package cn.c2p.mes.module.backend.dal.mysql.userinfo;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.backend.dal.dataobject.userinfo.UserInfoDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.backend.controller.admin.userinfo.vo.*;

/**
 * 轻MES-人员信息 Mapper
 *
 * @author QQ
 */
@Mapper
public interface UserInfoMapper extends BaseMapperX<UserInfoDO> {

    default PageResult<UserInfoDO> selectPage(UserInfoPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<UserInfoDO>()
                .eqIfPresent(UserInfoDO::getOpenId, reqVO.getOpenId())
                .eqIfPresent(UserInfoDO::getMobile, reqVO.getMobile())
                .likeIfPresent(UserInfoDO::getRealName, reqVO.getRealName())
                .eqIfPresent(UserInfoDO::getIdCardNumber, reqVO.getIdCardNumber())
                .likeIfPresent(UserInfoDO::getNickname, reqVO.getNickname())
                .eqIfPresent(UserInfoDO::getAvatar, reqVO.getAvatar())
                .eqIfPresent(UserInfoDO::getStatus, reqVO.getStatus())
                .eqIfPresent(UserInfoDO::getFadadaCustomerId, reqVO.getFadadaCustomerId())
                .eqIfPresent(UserInfoDO::getBankCardNo, reqVO.getBankCardNo())
                .likeIfPresent(UserInfoDO::getBankName, reqVO.getBankName())
                .eqIfPresent(UserInfoDO::getOpenBank, reqVO.getOpenBank())
                .eqIfPresent(UserInfoDO::getIsFaceVerified, reqVO.getIsFaceVerified())
                .eqIfPresent(UserInfoDO::getFaceModelId, reqVO.getFaceModelId())
                .eqIfPresent(UserInfoDO::getDeptId, reqVO.getDeptId())
                .and(reqVO.getHasContract() != null, w -> {
                    if (Boolean.TRUE.equals(reqVO.getHasContract())) {
                        w.isNotNull(UserInfoDO::getContractNo).ne(UserInfoDO::getContractNo, "");
                    } else {
                        w.and(ww -> ww.isNull(UserInfoDO::getContractNo).or().eq(UserInfoDO::getContractNo, ""));
                    }
                })
                .betweenIfPresent(UserInfoDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(UserInfoDO::getId));
    }

    default UserInfoDO selectByOpenId(String openId) {
        return selectOne(UserInfoDO::getOpenId, openId);
    }

    default UserInfoDO selectByContractNo(String contractNo) {
        return selectOne(UserInfoDO::getContractNo, contractNo);
    }

    /**
     * 按手机号查询，排除指定用户（用于实名认证时检测占用）
     */
    default UserInfoDO selectByMobileExcludeId(String mobile, Long excludeId) {
        return selectOne(new LambdaQueryWrapperX<UserInfoDO>()
                .eq(UserInfoDO::getMobile, mobile)
                .ne(UserInfoDO::getId, excludeId));
    }

    /**
     * 按身份证号查询，排除指定用户（用于实名认证时检测占用）
     */
    default UserInfoDO selectByIdCardNumberExcludeId(String idCardNumber, Long excludeId) {
        return selectOne(new LambdaQueryWrapperX<UserInfoDO>()
                .eq(UserInfoDO::getIdCardNumber, idCardNumber)
                .ne(UserInfoDO::getId, excludeId));
    }

}