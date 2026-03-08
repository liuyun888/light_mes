package cn.c2p.mes.module.backend.service.member;

import cn.c2p.mes.module.backend.controller.admin.member.vo.MemberLoginRespVO;
import cn.c2p.mes.module.backend.controller.admin.member.vo.WeixinMiniappLoginReqVO;

import jakarta.validation.Valid;

/**
 * 会员端认证 Service 接口
 * <p>
 * 微信小程序登录：通过 code 换取 openid（必选），可选传 phoneCode 获取手机号并完成注册信息。
 */
public interface MemberAuthService {

    /**
     * 微信小程序登录（openid 必选，手机号可选）
     * <p>
     * 使用 wx.login 的 code 换取 openid；可选传 getPhoneNumber 的 code 换取手机号。
     * 若 openId 对应无用户则创建账号再登录，若有则直接登录；有手机号时补充/更新手机号。
     *
     * @param reqVO 登录请求（code 必填，phoneCode 可选）
     * @return token + 用户信息
     */
    MemberLoginRespVO loginByWeixinMiniapp(@Valid WeixinMiniappLoginReqVO reqVO);

    /**
     * 绑定手机号（登录后可选）
     * <p>
     * 使用 getPhoneNumber 返回的 code 换取手机号并更新到当前会员账号。
     *
     * @param token    会员登录 token（请求头 Authorization: Bearer xxx）
     * @param phoneCode getPhoneNumber 返回的 code
     */
    void bindPhone(String token, String phoneCode);
}
