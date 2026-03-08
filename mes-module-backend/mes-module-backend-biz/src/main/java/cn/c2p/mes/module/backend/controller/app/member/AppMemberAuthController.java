package cn.c2p.mes.module.backend.controller.app.member;

import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.module.backend.controller.admin.member.vo.BindPhoneReqVO;
import cn.c2p.mes.module.backend.controller.admin.member.vo.MemberLoginRespVO;
import cn.c2p.mes.module.backend.controller.admin.member.vo.WeixinMiniappLoginReqVO;
import cn.c2p.mes.module.backend.service.member.MemberAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

/**
 * 小程序端 - 会员认证 Controller（/app-api 前缀，供小程序登录等）
 */
@Tag(name = "小程序端 - 会员认证")
@RestController
@RequestMapping("/member/auth")
@Validated
public class AppMemberAuthController {

    @Resource
    private MemberAuthService memberAuthService;

    @PostMapping("/weixin-miniapp-login")
    @Operation(summary = "微信小程序登录（code 换 openid，可选传 phoneCode 获取手机号）")
    @PermitAll
    public CommonResult<MemberLoginRespVO> weixinMiniappLogin(@Valid @RequestBody WeixinMiniappLoginReqVO reqVO) {
        MemberLoginRespVO result = memberAuthService.loginByWeixinMiniapp(reqVO);
        return success(result);
    }

    @PostMapping("/bind-phone")
    @Operation(summary = "绑定手机号（登录后可选）")
    @PermitAll
    public CommonResult<Boolean> bindPhone(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @Valid @RequestBody BindPhoneReqVO reqVO) {
        String token = null;
        if (StringUtils.hasText(authorization) && authorization.startsWith("Bearer ")) {
            token = authorization.substring(7);
        }
        if (token == null || token.isEmpty()) {
            return CommonResult.error(9003, "请先登录");
        }
        memberAuthService.bindPhone(token, reqVO.getPhoneCode());
        return success(true);
    }
}
