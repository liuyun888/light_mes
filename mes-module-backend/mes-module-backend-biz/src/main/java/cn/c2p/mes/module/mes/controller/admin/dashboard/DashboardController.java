package cn.c2p.mes.module.mes.controller.admin.dashboard;

import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.module.mes.controller.admin.dashboard.vo.*;
import cn.c2p.mes.module.mes.service.dashboard.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 统计看板")
@RestController
@RequestMapping("/mes/dashboard")
@Validated
public class DashboardController {

    @Resource
    private DashboardService dashboardService;

    @GetMapping("/home")
    @Operation(summary = "首页看板聚合数据")
    @PreAuthorize("@ss.hasPermission('mes:record:query')")
    public CommonResult<DashboardHomeRespVO> getHomeData(@Valid DashboardHomeReqVO reqVO) {
        return success(dashboardService.getHomeData(reqVO));
    }

    @GetMapping("/task-progress")
    @Operation(summary = "生产任务执行进展（按工序）")
    @PreAuthorize("@ss.hasPermission('mes:record:query')")
    public CommonResult<List<TaskProgressVO>> getTaskProgress(
            @RequestParam(defaultValue = "today") String timeRange,
            @RequestParam(defaultValue = "false") boolean includeNotStart) {
        return success(dashboardService.getTaskProgress(timeRange, includeNotStart));
    }

    @GetMapping("/work-order-progress/page")
    @Operation(summary = "工单进度报表分页")
    @PreAuthorize("@ss.hasPermission('mes:record:query')")
    public CommonResult<PageResult<WorkOrderProgressVO>> getWorkOrderProgress(@Valid WorkOrderProgressReqVO reqVO) {
        return success(dashboardService.getWorkOrderProgress(reqVO));
    }

    @GetMapping("/realtime-broadcast")
    @Operation(summary = "生产实时播报")
    @Parameter(name = "limit", description = "条数，默认20，最大100")
    @PreAuthorize("@ss.hasPermission('mes:record:query')")
    public CommonResult<List<RealtimeBroadcastVO>> getRealtimeBroadcast(@RequestParam(required = false) Integer limit) {
        return success(dashboardService.getRealtimeBroadcast(limit));
    }

    @GetMapping("/performance-metrics")
    @Operation(summary = "绩效指标（今日）")
    @PreAuthorize("@ss.hasPermission('mes:record:query')")
    public CommonResult<PerformanceMetricsVO> getPerformanceMetrics(
            @RequestParam(defaultValue = "today") String timeRange) {
        return success(dashboardService.getPerformanceMetrics(timeRange));
    }

    @GetMapping("/work-order-tab-counts")
    @Operation(summary = "工单进度 Tab 数量")
    @PreAuthorize("@ss.hasPermission('mes:record:query')")
    public CommonResult<WorkOrderTabCountsVO> getWorkOrderTabCounts() {
        return success(dashboardService.getWorkOrderTabCounts());
    }

}
