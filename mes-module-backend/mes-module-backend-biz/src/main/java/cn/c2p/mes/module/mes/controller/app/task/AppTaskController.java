package cn.c2p.mes.module.mes.controller.app.task;

import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.security.core.util.SecurityFrameworkUtils;
import cn.c2p.mes.module.mes.controller.admin.task.vo.TaskDetailRespVO;
import cn.c2p.mes.module.mes.controller.admin.task.vo.TaskRespVO;
import cn.c2p.mes.module.mes.controller.app.task.vo.AppMyTaskPageReqVO;
import cn.c2p.mes.module.mes.controller.app.task.vo.AppTaskDetailRespVO;
import cn.c2p.mes.module.mes.service.task.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.c2p.mes.framework.common.exception.enums.GlobalErrorCodeConstants.UNAUTHORIZED;
import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

@Tag(name = "用户 App - 工序任务")
@RestController
@RequestMapping("/mes/task")
@Validated
public class AppTaskController {

    @Resource
    private TaskService taskService;

    @GetMapping("/my")
    @Operation(summary = "我的任务（执行中工单且被指派人包含当前用户）")
    public CommonResult<List<TaskRespVO>> getMyTasks(@RequestParam(value = "status", required = false) Integer status) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            throw exception(UNAUTHORIZED);
        }
        return success(taskService.getMyTasks(userId, status));
    }

    @GetMapping("/my-page")
    @Operation(summary = "我的任务分页（执行中工单）")
    public CommonResult<PageResult<TaskRespVO>> getMyTaskPage(@Valid AppMyTaskPageReqVO pageReqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            throw exception(UNAUTHORIZED);
        }
        return success(taskService.getMyTaskPage(pageReqVO, userId));
    }

    @GetMapping("/get")
    @Operation(summary = "任务详情（须为被指派人）")
    public CommonResult<TaskDetailRespVO> getTask(@RequestParam("id") Long id) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            throw exception(UNAUTHORIZED);
        }
        return success(taskService.getAppTaskDetail(id, userId));
    }

    @GetMapping("/{id:\\d+}")
    @Operation(summary = "任务详情（报工页：含不良项/采集字段/指导书/最近报工）")
    public CommonResult<AppTaskDetailRespVO> getTaskDetailForReport(@PathVariable("id") Long id) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            throw exception(UNAUTHORIZED);
        }
        return success(taskService.getAppTaskDetailFull(id, userId));
    }

}
