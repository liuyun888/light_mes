package cn.c2p.mes.module.backend.service.member;

import cn.binarywang.wx.miniapp.bean.WxMaPhoneNumberInfo;
import cn.c2p.mes.framework.common.enums.CommonStatusEnum;
import cn.c2p.mes.framework.common.enums.UserTypeEnum;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.module.backend.controller.admin.member.vo.MemberLoginRespVO;
import cn.c2p.mes.module.backend.controller.admin.member.vo.MemberUserInfoRespVO;
import cn.c2p.mes.module.backend.controller.admin.member.vo.WeixinMiniappLoginReqVO;
import cn.c2p.mes.module.backend.dal.dataobject.userinfo.UserInfoDO;
import cn.c2p.mes.module.backend.dal.mysql.userinfo.UserInfoMapper;
import cn.c2p.mes.module.backend.service.userinfo.UserInfoService;
import cn.c2p.mes.module.system.enums.social.SocialTypeEnum;
import cn.c2p.mes.module.system.service.social.SocialClientService;
import com.xingyuv.jushauth.model.AuthUser;
import jakarta.annotation.Resource;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 会员端认证 Service 实现
 * <p>
 * 微信小程序登录：code 换 openid（必选），phoneCode 可选；无用户则创建后登录，有则直接登录。
 */
@Service
@Validated
public class MemberAuthServiceImpl implements MemberAuthService {

    private static final String MEMBER_TOKEN_KEY_PREFIX = "member_token:";
    private static final long MEMBER_TOKEN_EXPIRE_DAYS = 7;

    @Resource
    private SocialClientService socialClientService;
    @Resource
    private UserInfoService userInfoService;
    @Resource
    private UserInfoMapper userInfoMapper;
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MemberLoginRespVO loginByWeixinMiniapp(WeixinMiniappLoginReqVO reqVO) {
        // 1. code 换取 openid
        AuthUser authUser = socialClientService.getAuthUser(
                SocialTypeEnum.WECHAT_MINI_APP.getType(),
                UserTypeEnum.MEMBER.getValue(),
                reqVO.getCode(),
                null);
        String openId = authUser.getUuid();
        if (openId == null || openId.isEmpty()) {
            throw exception(WECHAT_LOGIN_OPENID_EMPTY);
        }

        // 2. phoneCode 可选：有则换取手机号，无则仅用 openid 登录/注册
        String mobile = null;
        if (reqVO.getPhoneCode() != null && !reqVO.getPhoneCode().isEmpty()) {
            WxMaPhoneNumberInfo phoneInfo = socialClientService.getWxMaPhoneNumberInfo(
                    UserTypeEnum.MEMBER.getValue(),
                    reqVO.getPhoneCode());
            mobile = phoneInfo != null ? phoneInfo.getPhoneNumber() : null;
        }

        // 3. 按 openId 查用户，无则创建（仅 openid 也可完成注册）
        boolean isNewUser = false;
        UserInfoDO userInfo = userInfoService.getUserInfoByOpenId(openId);
        if (userInfo == null) {
            isNewUser = true;
            // mobile 表字段 NOT NULL，未获取到手机号时用空字符串，后续可通过 bindPhone 或再次登录传 phoneCode 补充
            userInfo = UserInfoDO.builder()
                    .openId(openId)
                    .mobile(mobile != null ? mobile : "")
                    .nickname(authUser.getNickname())
                    .avatar(authUser.getAvatar())
                    .status(CommonStatusEnum.ENABLE.getStatus())
                    .isFaceVerified(false)
                    .build();
            userInfoMapper.insert(userInfo);
        } else {
            // 已有用户且本次带了手机号：若当前无手机号则更新，完成注册信息
            if (mobile != null && !mobile.isEmpty() && (userInfo.getMobile() == null || userInfo.getMobile().isEmpty())) {
                userInfo.setMobile(mobile);
                userInfoMapper.updateById(userInfo);
            }
        }

        // 4. 生成 token 并存入 Redis
        String token = UUID.randomUUID().toString().replace("-", "");
        String tokenKey = MEMBER_TOKEN_KEY_PREFIX + token;
        stringRedisTemplate.opsForValue().set(tokenKey, String.valueOf(userInfo.getId()), MEMBER_TOKEN_EXPIRE_DAYS, TimeUnit.DAYS);

        // 5. 组装返回
        MemberLoginRespVO resp = new MemberLoginRespVO();
        resp.setToken(token);
        MemberUserInfoRespVO userInfoVO = BeanUtils.toBean(userInfo, MemberUserInfoRespVO.class);
        resp.setUserInfo(userInfoVO);
        // 需签约：新用户或未填实名/身份证；若已人脸认证通过或已有合同编号则视为已完成
        boolean missingRealName = !StringUtils.hasText(userInfo.getRealName())
                || !StringUtils.hasText(userInfo.getIdCardNumber());
        boolean alreadyVerified = Boolean.TRUE.equals(userInfo.getIsFaceVerified())
                || StringUtils.hasText(userInfo.getContractNo());
        resp.setNeedSign((isNewUser || missingRealName) && !alreadyVerified);
        return resp;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindPhone(String token, String phoneCode) {
        String tokenKey = MEMBER_TOKEN_KEY_PREFIX + token;
        String userIdStr = stringRedisTemplate.opsForValue().get(tokenKey);
        if (userIdStr == null || userIdStr.isEmpty()) {
            throw exception(MEMBER_TOKEN_INVALID);
        }
        Long userId = Long.parseLong(userIdStr);
        WxMaPhoneNumberInfo phoneInfo = socialClientService.getWxMaPhoneNumberInfo(
                UserTypeEnum.MEMBER.getValue(),
                phoneCode);
        String mobile = phoneInfo != null ? phoneInfo.getPhoneNumber() : null;
        if (mobile == null || mobile.isEmpty()) {
            throw exception(WECHAT_PHONE_EMPTY);
        }
        UserInfoDO userInfo = userInfoMapper.selectById(userId);
        if (userInfo == null) {
            throw exception(USER_INFO_NOT_EXISTS);
        }
        userInfo.setMobile(mobile);
        userInfoMapper.updateById(userInfo);
    }
}
