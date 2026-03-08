package cn.c2p.mes.module.backend.controller.admin.member;

import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.module.backend.controller.admin.member.vo.worktask.MemberWorkTaskPageReqVO;
import cn.c2p.mes.module.backend.controller.admin.member.vo.worktask.MemberWorkTaskRespVO;
import cn.c2p.mes.module.backend.service.member.MemberWorkTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import static cn.c2p.mes.framework.common.pojo.CommonResult.success;
import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.MEMBER_TOKEN_INVALID;

/**
 * 会员端 - 任务大厅 Controller
 */
@Tag(name = "会员端 - 任务大厅")
@RestController
@RequestMapping("/member/work-task")
public class MemberWorkTaskController {

    private static final String MEMBER_TOKEN_KEY_PREFIX = "member_token:";

    @Resource
    private MemberWorkTaskService memberWorkTaskService;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 任务大厅分页
     */
    @GetMapping("/page")
    @Operation(summary = "任务大厅分页")
    @PermitAll
    public CommonResult<PageResult<MemberWorkTaskRespVO>> getTaskPage(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @Valid MemberWorkTaskPageReqVO reqVO) {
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
        PageResult<MemberWorkTaskRespVO> pageResult = memberWorkTaskService.getTaskPage(userId, reqVO);
        return success(pageResult);
    }

    /**
     * 获取单条任务详情（会员端）
     */
    @GetMapping("/get")
    @Operation(summary = "获取任务详情")
    @PermitAll
    public CommonResult<MemberWorkTaskRespVO> getTask(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam("id") Long taskId) {
        Long userId = getUserIdFromToken(authorization);
        MemberWorkTaskRespVO vo = memberWorkTaskService.getTask(userId, taskId);
        return success(vo);
    }

    /**
     * 认领任务
     */
    @PostMapping("/receive")
    @Operation(summary = "认领任务")
    @PermitAll
    public CommonResult<Long> receiveTask(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam("taskId") Long taskId) {
        Long userId = getUserIdFromToken(authorization);
        Long orderId = memberWorkTaskService.receiveTask(userId, taskId);
        return success(orderId);
    }

    private Long getUserIdFromToken(String authorization) {
        String token = null;
        if (StringUtils.hasText(authorization) && authorization.startsWith("Bearer ")) {
            token = authorization.substring(7);
        }
        if (token == null || token.isEmpty()) {
            throw exception(MEMBER_TOKEN_INVALID);
        }
        String tokenKey = MEMBER_TOKEN_KEY_PREFIX + token;
        String userIdStr = stringRedisTemplate.opsForValue().get(tokenKey);
        if (userIdStr == null || userIdStr.isEmpty()) {
            throw exception(MEMBER_TOKEN_INVALID);
        }
        return Long.parseLong(userIdStr);
    }
}
