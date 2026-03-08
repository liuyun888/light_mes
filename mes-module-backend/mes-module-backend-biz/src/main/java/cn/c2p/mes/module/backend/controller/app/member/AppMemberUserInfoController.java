package cn.c2p.mes.module.backend.controller.app.member;

import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.module.backend.controller.admin.member.vo.MemberUserInfoRespVO;
import cn.c2p.mes.module.backend.controller.admin.member.vo.MemberUserInfoUpdateReqVO;
import cn.c2p.mes.module.backend.service.member.MemberUserInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import static cn.c2p.mes.framework.common.pojo.CommonResult.success;
import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.MEMBER_TOKEN_INVALID;

/**
 * 小程序端 - 会员用户信息 Controller（/app-api 前缀，供小程序/APP 使用）
 */
@Tag(name = "小程序端 - 会员用户信息")
@RestController
@RequestMapping("/member/userinfo")
public class AppMemberUserInfoController {

    private static final String MEMBER_TOKEN_KEY_PREFIX = "member_token:";

    @Resource
    private MemberUserInfoService memberUserInfoService;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/me")
    @Operation(summary = "获取当前用户信息")
    public CommonResult<MemberUserInfoRespVO> getMe(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        String token = parseToken(authorization);
        if (token == null) {
            return CommonResult.error(9003, "请先登录");
        }
        Long userId = getUserIdFromToken(token);
        MemberUserInfoRespVO userInfo = memberUserInfoService.getCurrentUserInfo(userId);
        if (userInfo == null) {
            return CommonResult.error(9004, "用户不存在");
        }
        return success(userInfo);
    }

    /**
     * 更新用户信息（实名认证：真实姓名、身份证号、手机号等，供小程序「提交并前往签约」使用）
     */
    @PutMapping("/update")
    @Operation(summary = "更新用户信息（小程序实名认证）")
    public CommonResult<Boolean> updateUserInfo(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @Valid @RequestBody MemberUserInfoUpdateReqVO reqVO) {
        String token = parseToken(authorization);
        if (token == null) {
            return CommonResult.error(9003, "请先登录");
        }
        Long userId = getUserIdFromToken(token);
        reqVO.setId(userId);
        memberUserInfoService.updateUserInfo(reqVO);
        return success(true);
    }

    /**
     * 人脸识别校验失败时上报，将当前用户的签约状态、人脸状态置为未签约、未人脸
     */
    @PutMapping("/face-auth-fail")
    @Operation(summary = "人脸校验失败时重置签约与人脸状态")
    public CommonResult<Boolean> faceAuthFail(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        String token = parseToken(authorization);
        if (token == null) {
            return CommonResult.error(9003, "请先登录");
        }
        Long userId = getUserIdFromToken(token);
        memberUserInfoService.resetFaceAndContractStatus(userId);
        return success(true);
    }

    private String parseToken(String authorization) {
        if (StringUtils.hasText(authorization) && authorization.startsWith("Bearer ")) {
            String t = authorization.substring(7);
            return StringUtils.hasText(t) ? t : null;
        }
        return null;
    }

    private Long getUserIdFromToken(String token) {
        String tokenKey = MEMBER_TOKEN_KEY_PREFIX + token;
        String userIdStr = stringRedisTemplate.opsForValue().get(tokenKey);
        if (userIdStr == null || userIdStr.isEmpty()) {
            throw exception(MEMBER_TOKEN_INVALID);
        }
        return Long.parseLong(userIdStr);
    }
}
