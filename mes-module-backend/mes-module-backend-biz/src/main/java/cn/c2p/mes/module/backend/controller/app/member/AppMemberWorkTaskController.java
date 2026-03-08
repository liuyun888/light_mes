package cn.c2p.mes.module.backend.controller.app.member;

import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.module.backend.controller.admin.member.vo.worktask.MemberWorkOrderPageReqVO;
import cn.c2p.mes.module.backend.controller.admin.member.vo.worktask.MemberWorkOrderRespVO;
import cn.c2p.mes.module.backend.controller.admin.member.vo.worktask.MemberWorkTaskPageReqVO;
import cn.c2p.mes.module.backend.controller.admin.member.vo.worktask.MemberWorkTaskRespVO;
import cn.c2p.mes.module.backend.service.member.MemberWorkTaskService;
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
 * 小程序端 - 任务大厅 Controller（/app-api 前缀，供小程序任务大厅使用）
 */
@Tag(name = "小程序端 - 任务大厅")
@RestController
@RequestMapping("/member/work-task")
public class AppMemberWorkTaskController {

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
    public CommonResult<PageResult<MemberWorkTaskRespVO>> getTaskPage(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @Valid MemberWorkTaskPageReqVO reqVO) {
        Long userId = getUserIdFromToken(authorization);
        PageResult<MemberWorkTaskRespVO> pageResult = memberWorkTaskService.getTaskPage(userId, reqVO);
        return success(pageResult);
    }

    /**
     * 获取单条任务详情（会员端）
     */
    @GetMapping("/get")
    @Operation(summary = "获取任务详情")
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
    public CommonResult<Long> receiveTask(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam("taskId") Long taskId) {
        Long userId = getUserIdFromToken(authorization);
        Long orderId = memberWorkTaskService.receiveTask(userId, taskId);
        return success(orderId);
    }

    /**
     * 去完成（工单状态从待执行变为待审核，PC 端可确认完成/未完成）
     */
    @PostMapping("/submit")
    @Operation(summary = "去完成")
    public CommonResult<Boolean> submitTask(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam("taskId") Long taskId) {
        Long userId = getUserIdFromToken(authorization);
        memberWorkTaskService.submitTask(userId, taskId);
        return success(true);
    }

    /**
     * 我的工单分页（待完成任务 status=pending；已完成任务 status=completed，按完成时间倒序，含税后佣金）
     */
    @GetMapping("/my-orders")
    @Operation(summary = "我的工单分页")
    public CommonResult<PageResult<MemberWorkOrderRespVO>> getMyWorkOrderPage(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @Valid MemberWorkOrderPageReqVO reqVO) {
        Long userId = getUserIdFromToken(authorization);
        PageResult<MemberWorkOrderRespVO> pageResult = memberWorkTaskService.getMyWorkOrderPage(userId, reqVO);
        return success(pageResult);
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
