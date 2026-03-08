package cn.c2p.mes.module.backend.controller.admin.member;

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
 * 会员端 - 用户信息 Controller
 */
@Tag(name = "会员端 - 用户信息")
@RestController
@RequestMapping("/member/userinfo")
public class MemberUserInfoController {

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
        String token = null;
        if (StringUtils.hasText(authorization) && authorization.startsWith("Bearer ")) {
            token = authorization.substring(7);
        }
        if (token == null || token.isEmpty()) {
            return CommonResult.error(9003, "请先登录");
        }
        String tokenKey = MEMBER_TOKEN_KEY_PREFIX + token;
        String userIdStr = stringRedisTemplate.opsForValue().get(tokenKey);
        if (userIdStr == null || userIdStr.isEmpty()) {
            throw exception(MEMBER_TOKEN_INVALID);
        }
        Long userId = Long.parseLong(userIdStr);
        MemberUserInfoRespVO userInfo = memberUserInfoService.getCurrentUserInfo(userId);
        if (userInfo == null) {
            return CommonResult.error(9004, "用户不存在");
        }
        return success(userInfo);
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/update")
    @Operation(summary = "更新用户信息")
    public CommonResult<Boolean> updateUserInfo(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @Valid @RequestBody MemberUserInfoUpdateReqVO reqVO) {
        String token = null;
        if (StringUtils.hasText(authorization) && authorization.startsWith("Bearer ")) {
            token = authorization.substring(7);
        }
        if (token == null || token.isEmpty()) {
            return CommonResult.error(9003, "请先登录");
        }
        String tokenKey = MEMBER_TOKEN_KEY_PREFIX + token;
        String userIdStr = stringRedisTemplate.opsForValue().get(tokenKey);
        if (userIdStr == null || userIdStr.isEmpty()) {
            throw exception(MEMBER_TOKEN_INVALID);
        }
        Long userId = Long.parseLong(userIdStr);
        reqVO.setId(userId);
        memberUserInfoService.updateUserInfo(reqVO);
        return success(true);
    }
}
