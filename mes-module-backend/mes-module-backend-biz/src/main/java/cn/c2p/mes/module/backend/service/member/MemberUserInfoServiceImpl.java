package cn.c2p.mes.module.backend.service.member;

import cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.module.backend.controller.admin.member.vo.MemberUserInfoRespVO;
import cn.c2p.mes.module.backend.controller.admin.member.vo.MemberUserInfoUpdateReqVO;
import cn.c2p.mes.module.backend.dal.dataobject.userinfo.UserInfoDO;
import cn.c2p.mes.module.backend.dal.mysql.userinfo.UserInfoMapper;
import cn.c2p.mes.module.backend.service.userinfo.UserInfoService;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.HashSet;
import java.util.Set;

import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 会员端用户信息 Service 实现
 */
@Service
public class MemberUserInfoServiceImpl implements MemberUserInfoService {

    @Resource
    private UserInfoMapper userInfoMapper;
    @Resource
    private UserInfoService userInfoService;

    @Override
    public MemberUserInfoRespVO getCurrentUserInfo(Long userId) {
        UserInfoDO userInfo = userInfoService.getUserInfo(userId);
        if (userInfo == null) {
            return null;
        }
        MemberUserInfoRespVO vo = BeanUtils.toBean(userInfo, MemberUserInfoRespVO.class);
        // 未填实名/身份证时需签约；若已人脸认证通过或已有合同编号，则视为已完成，不再提示需签约
        boolean missingRealName = !StringUtils.hasText(userInfo.getRealName()) || !StringUtils.hasText(userInfo.getIdCardNumber());
        boolean alreadyVerified = Boolean.TRUE.equals(userInfo.getIsFaceVerified()) || StringUtils.hasText(userInfo.getContractNo());
        boolean needSign = missingRealName && !alreadyVerified;
        vo.setNeedSign(needSign);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserInfo(MemberUserInfoUpdateReqVO reqVO) {
        Long currentId = reqVO.getId();
        UserInfoDO userInfo = userInfoMapper.selectById(currentId);
        if (userInfo == null) {
            throw ServiceExceptionUtil.exception(USER_INFO_NOT_EXISTS);
        }

        Set<Long> toRemoveIds = new HashSet<>();

        if (StringUtils.hasText(reqVO.getMobile())) {
            UserInfoDO occupier = userInfoMapper.selectByMobileExcludeId(reqVO.getMobile(), currentId);
            if (occupier != null) {
                if (isRealNameVerified(occupier)) {
                    throw ServiceExceptionUtil.exception(MOBILE_ALREADY_VERIFIED);
                }
                toRemoveIds.add(occupier.getId());
            }
        }
        if (StringUtils.hasText(reqVO.getIdCardNumber())) {
            UserInfoDO occupier = userInfoMapper.selectByIdCardNumberExcludeId(reqVO.getIdCardNumber(), currentId);
            if (occupier != null) {
                if (isRealNameVerified(occupier)) {
                    throw ServiceExceptionUtil.exception(ID_CARD_ALREADY_VERIFIED);
                }
                toRemoveIds.add(occupier.getId());
            }
        }

        for (Long occupierId : toRemoveIds) {
            userInfoMapper.update(null, new LambdaUpdateWrapper<UserInfoDO>()
                    .set(UserInfoDO::getMobile, occupierId)
                    .set(UserInfoDO::getIdCardNumber, occupierId)
                    .set(UserInfoDO::getRealName, occupierId)
                    .eq(UserInfoDO::getId, occupierId));
            userInfoMapper.deleteById(occupierId);
        }

        // 仅在有内容时更新，避免用空串覆盖为同一密文
        if (StringUtils.hasText(reqVO.getRealName())) {
            userInfo.setRealName(reqVO.getRealName());
        }
        if (StringUtils.hasText(reqVO.getIdCardNumber())) {
            userInfo.setIdCardNumber(reqVO.getIdCardNumber());
        }
        if (StringUtils.hasText(reqVO.getMobile())) {
            userInfo.setMobile(reqVO.getMobile());
        }
        if (reqVO.getBankCardNo() != null) {
            userInfo.setBankCardNo(StringUtils.hasText(reqVO.getBankCardNo()) ? reqVO.getBankCardNo().trim().replace(" ", "") : null);
        }
        if (reqVO.getOpenBank() != null) {
            userInfo.setOpenBank(StringUtils.hasText(reqVO.getOpenBank()) ? reqVO.getOpenBank().trim() : null);
        }
        if (reqVO.getNickname() != null) {
            userInfo.setNickname(reqVO.getNickname());
        }
        if (reqVO.getAvatar() != null) {
            userInfo.setAvatar(reqVO.getAvatar());
        }
        // 修改了姓名、身份证、手机、银行卡、开户行任一敏感信息时，清除人脸认证与签约状态，需重新人脸识别与签约
        boolean sensitiveChanged = StringUtils.hasText(reqVO.getRealName()) || StringUtils.hasText(reqVO.getIdCardNumber())
                || StringUtils.hasText(reqVO.getMobile()) || reqVO.getBankCardNo() != null || reqVO.getOpenBank() != null;
        if (sensitiveChanged) {
            userInfo.setIsFaceVerified(false);
            userInfo.setFaceModelId(null);
            userInfo.setContractNo(null);
            userInfo.setContractUrl(null);
        }
        userInfoMapper.updateById(userInfo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetFaceAndContractStatus(Long userId) {
        UserInfoDO userInfo = userInfoMapper.selectById(userId);
        if (userInfo == null) {
            return;
        }
        userInfo.setIsFaceVerified(false);
        userInfo.setFaceModelId(null);
        userInfo.setContractNo(null);
        userInfo.setContractUrl(null);
        userInfoMapper.updateById(userInfo);
    }

    /**
     * 是否已完成实名认证且通过（有姓名、身份证，且已签约或人脸认证通过）
     */
    private boolean isRealNameVerified(UserInfoDO u) {
        if (!StringUtils.hasText(u.getRealName()) || !StringUtils.hasText(u.getIdCardNumber())) {
            return false;
        }
        return StringUtils.hasText(u.getContractNo()) || Boolean.TRUE.equals(u.getIsFaceVerified());
    }
}
