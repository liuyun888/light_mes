package cn.c2p.mes.module.mes.service.dashboard;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.module.mes.controller.admin.dashboard.vo.*;
import cn.c2p.mes.module.mes.controller.app.dashboard.vo.AppDashboardHomeRespVO;
import cn.c2p.mes.module.mes.controller.app.dashboard.vo.AppDashboardSummaryVO;

import java.util.List;

public interface DashboardService {

    DashboardHomeRespVO getHomeData(DashboardHomeReqVO reqVO);

    List<TaskProgressVO> getTaskProgress(String timeRange, boolean includeNotStart);

    PageResult<WorkOrderProgressVO> getWorkOrderProgress(WorkOrderProgressReqVO reqVO);

    List<RealtimeBroadcastVO> getRealtimeBroadcast(Integer limit);

    PerformanceMetricsVO getPerformanceMetrics(String timeRange);

    WorkOrderTabCountsVO getWorkOrderTabCounts();

    BoardDataRespVO getBoardData();

    /** 小程序：今日绩效 + 少量任务进展 + 播报 */
    AppDashboardSummaryVO getAppSummary();

    /** 小程序工作台首页（我的任务/今日报工/待审批等） */
    AppDashboardHomeRespVO getAppWorkbenchHome(Long userId, boolean canApprove);

}
