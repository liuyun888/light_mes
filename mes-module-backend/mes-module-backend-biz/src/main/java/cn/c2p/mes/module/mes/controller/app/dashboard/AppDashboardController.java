package cn.c2p.mes.module.mes.controller.app.dashboard;

import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.security.core.service.SecurityFrameworkService;
import cn.c2p.mes.framework.security.core.util.SecurityFrameworkUtils;
import cn.c2p.mes.module.mes.controller.admin.dashboard.vo.*;
import cn.c2p.mes.module.mes.controller.app.dashboard.vo.AppDashboardHomeRespVO;
import cn.c2p.mes.module.mes.controller.app.dashboard.vo.AppDashboardSummaryVO;
import cn.c2p.mes.module.mes.service.dashboard.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.c2p.mes.framework.common.exception.enums.GlobalErrorCodeConstants.UNAUTHORIZED;
import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

@Tag(name = "用户 App - 统计看板")
@RestController
@RequestMapping("/mes/dashboard")
@Validated
public class AppDashboardController {

    @Resource
    private DashboardService dashboardService;
    @Resource
    private SecurityFrameworkService securityFrameworkService;

    @GetMapping("/home")
    @Operation(summary = "工作台首页（我的任务/今日报工/待审批等）")
    public CommonResult<AppDashboardHomeRespVO> home() {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            throw exception(UNAUTHORIZED);
        }
        boolean canApprove = securityFrameworkService.hasPermission("mes:record:approve");
        return success(dashboardService.getAppWorkbenchHome(userId, canApprove));
    }

    @GetMapping("/app-summary")
    @Operation(summary = "小程序首页看板摘要")
    public CommonResult<AppDashboardSummaryVO> appSummary() {
        return success(dashboardService.getAppSummary());
    }

    @GetMapping("/task-progress")
    @Operation(summary = "任务进展（按工序）")
    public CommonResult<List<TaskProgressVO>> taskProgress(
            @RequestParam(defaultValue = "today") String timeRange,
            @RequestParam(defaultValue = "false") boolean includeNotStart) {
        return success(dashboardService.getTaskProgress(timeRange, includeNotStart));
    }

    @GetMapping("/realtime-broadcast")
    @Operation(summary = "实时播报")
    public CommonResult<List<RealtimeBroadcastVO>> broadcast(@RequestParam(required = false) Integer limit) {
        return success(dashboardService.getRealtimeBroadcast(limit));
    }

    @GetMapping("/performance-metrics")
    @Operation(summary = "今日绩效指标")
    public CommonResult<PerformanceMetricsVO> performance() {
        return success(dashboardService.getPerformanceMetrics("today"));
    }

}
