package cn.c2p.mes.module.mes.service.dashboard;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.module.mes.controller.admin.dashboard.vo.*;
import cn.c2p.mes.module.mes.controller.app.dashboard.vo.AppDashboardHomeRespVO;
import cn.c2p.mes.module.mes.controller.app.dashboard.vo.AppDashboardSummaryVO;
import cn.c2p.mes.module.mes.controller.app.dashboard.vo.AppRecentWorkOrderVO;
import cn.c2p.mes.module.mes.dal.dataobject.statistics.PerformanceMetricsRow;
import cn.c2p.mes.module.mes.dal.dataobject.statistics.RealtimeBroadcastRow;
import cn.c2p.mes.module.mes.dal.dataobject.statistics.TaskProgressRow;
import cn.c2p.mes.module.mes.dal.dataobject.workorder.WorkOrderDO;
import cn.c2p.mes.module.mes.dal.mysql.app.MesAppApiMapper;
import cn.c2p.mes.module.mes.dal.mysql.dashboard.DashboardMapper;
import cn.c2p.mes.module.mes.dal.mysql.workorder.WorkOrderMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DashboardServiceImpl implements DashboardService {

    @Resource
    private DashboardMapper dashboardMapper;
    @Resource
    private WorkOrderMapper workOrderMapper;
    @Resource
    private MesAppApiMapper mesAppApiMapper;

    @Override
    public DashboardHomeRespVO getHomeData(DashboardHomeReqVO reqVO) {
        DashboardHomeRespVO vo = new DashboardHomeRespVO();
        vo.setPerformance(getPerformanceMetrics("today"));
        String tr = reqVO.getTaskTimeRange() != null ? reqVO.getTaskTimeRange() : "today";
        boolean inc = Boolean.TRUE.equals(reqVO.getTaskIncludeNotStart());
        vo.setTaskProgress(getTaskProgress(tr, inc).stream().limit(10).toList());
        vo.setRealtimeBroadcast(getRealtimeBroadcast(15));
        vo.setWorkOrderTabCounts(getWorkOrderTabCounts());
        return vo;
    }

    @Override
    public List<TaskProgressVO> getTaskProgress(String timeRange, boolean includeNotStart) {
        LocalDateTime[] range = DashboardTimeUtils.rangeForTaskProgress(timeRange);
        List<TaskProgressRow> rows = dashboardMapper.selectTaskProgress(
                range[0], range[1], includeNotStart ? 1 : 0);
        return BeanUtils.toBean(rows, TaskProgressVO.class);
    }

    @Override
    public PageResult<WorkOrderProgressVO> getWorkOrderProgress(WorkOrderProgressReqVO reqVO) {
        LocalDateTime now = LocalDateTime.now();
        var wrapper = WorkOrderProgressQueryHelper.buildWrapper(reqVO.getViewType(), now);
        PageResult<WorkOrderDO> page = workOrderMapper.selectPage(reqVO, wrapper);
        List<WorkOrderProgressVO> list = page.getList().stream()
                .map(o -> toWorkOrderProgressVO(o, now))
                .collect(Collectors.toList());
        return new PageResult<>(list, page.getTotal());
    }

    private WorkOrderProgressVO toWorkOrderProgressVO(WorkOrderDO o, LocalDateTime now) {
        WorkOrderProgressVO vo = BeanUtils.toBean(o, WorkOrderProgressVO.class);
        vo.setOrderNo(o.getOrderNo());
        BigDecimal plan = o.getPlanQty() == null ? BigDecimal.ZERO : o.getPlanQty();
        BigDecimal good = o.getGoodQty() == null ? BigDecimal.ZERO : o.getGoodQty();
        if (plan.compareTo(BigDecimal.ZERO) > 0) {
            vo.setProgressPercent(good.multiply(BigDecimal.valueOf(100))
                    .divide(plan, 2, RoundingMode.HALF_UP));
        } else {
            vo.setProgressPercent(BigDecimal.ZERO);
        }
        boolean unfinished = o.getStatus() != null && o.getStatus() != 2 && o.getStatus() != 3;
        vo.setIsOverdue(Boolean.FALSE);
        if (unfinished && o.getPlanEnd() != null && o.getPlanEnd().isBefore(now)) {
            vo.setIsOverdue(Boolean.TRUE);
        }
        return vo;
    }

    @Override
    public List<RealtimeBroadcastVO> getRealtimeBroadcast(Integer limit) {
        int lim = limit == null || limit < 1 ? 20 : Math.min(limit, 100);
        List<RealtimeBroadcastRow> rows = dashboardMapper.selectRealtimeBroadcast(lim);
        List<RealtimeBroadcastVO> list = BeanUtils.toBean(rows, RealtimeBroadcastVO.class);
        for (int i = 0; i < list.size(); i++) {
            RealtimeBroadcastVO v = list.get(i);
            RealtimeBroadcastRow r = rows.get(i);
            v.setDisplayText(formatBroadcast(r));
        }
        return list;
    }

    private String formatBroadcast(RealtimeBroadcastRow r) {
        String user = r.getUserName() != null ? r.getUserName() : "员工";
        String order = r.getOrderNo() != null ? r.getOrderNo() : "-";
        String proc = r.getProcedureName() != null ? r.getProcedureName() : "工序";
        String good = r.getGoodQty() != null ? r.getGoodQty().stripTrailingZeros().toPlainString() : "0";
        String def = r.getDefectQty() != null ? r.getDefectQty().stripTrailingZeros().toPlainString() : "0";
        return String.format("%s 在工单[%s]报工[%s]，良品 %s，不良 %s", user, order, proc, good, def);
    }

    @Override
    public PerformanceMetricsVO getPerformanceMetrics(String timeRange) {
        // MVP：仅实现今日聚合；其它 range 仍返回今日（可后续扩展）
        PerformanceMetricsRow row = dashboardMapper.selectPerformanceMetricsToday();
        PerformanceMetricsVO vo = new PerformanceMetricsVO();
        if (row == null) {
            vo.setTodayReportCount(0L);
            vo.setTodayGoodQty(BigDecimal.ZERO);
            vo.setTodayDefectQty(BigDecimal.ZERO);
            vo.setTodayDefectRatePercent(BigDecimal.ZERO);
            vo.setProcessingWorkOrderCount(0L);
            return vo;
        }
        vo.setTodayReportCount(row.getTodayReportCount());
        vo.setTodayGoodQty(nz(row.getTodayGoodQty()));
        vo.setTodayDefectQty(nz(row.getTodayDefectQty()));
        vo.setProcessingWorkOrderCount(row.getProcessingWorkOrderCount());
        BigDecimal g = vo.getTodayGoodQty();
        BigDecimal d = vo.getTodayDefectQty();
        BigDecimal sum = g.add(d);
        if (sum.compareTo(BigDecimal.ZERO) > 0) {
            vo.setTodayDefectRatePercent(d.multiply(BigDecimal.valueOf(100))
                    .divide(sum, 2, RoundingMode.HALF_UP));
        } else {
            vo.setTodayDefectRatePercent(BigDecimal.ZERO);
        }
        return vo;
    }

    private static BigDecimal nz(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    @Override
    public WorkOrderTabCountsVO getWorkOrderTabCounts() {
        LocalDateTime now = LocalDateTime.now();
        WorkOrderTabCountsVO c = new WorkOrderTabCountsVO();
        c.setNotStart(workOrderMapper.selectCount(WorkOrderProgressQueryHelper.buildWrapper("not_start", now)));
        c.setProcessing(workOrderMapper.selectCount(WorkOrderProgressQueryHelper.buildWrapper("processing", now)));
        c.setDue3days(workOrderMapper.selectCount(WorkOrderProgressQueryHelper.buildWrapper("due_3days", now)));
        c.setOverdue(workOrderMapper.selectCount(WorkOrderProgressQueryHelper.buildWrapper("overdue", now)));
        c.setOverdueDone(workOrderMapper.selectCount(WorkOrderProgressQueryHelper.buildWrapper("overdue_done", now)));
        c.setTodayDone(workOrderMapper.selectCount(WorkOrderProgressQueryHelper.buildWrapper("today_done", now)));
        c.setMonthDone(workOrderMapper.selectCount(WorkOrderProgressQueryHelper.buildWrapper("month_done", now)));
        return c;
    }

    @Override
    public BoardDataRespVO getBoardData() {
        BoardDataRespVO b = new BoardDataRespVO();
        PerformanceMetricsVO perf = getPerformanceMetrics("today");
        b.setTodayGoodQty(perf.getTodayGoodQty());
        b.setTodayDefectQty(perf.getTodayDefectQty());
        b.setCurrentShiftQty(perf.getTodayGoodQty());

        WorkOrderProgressReqVO q = new WorkOrderProgressReqVO();
        q.setPageNo(1);
        q.setPageSize(20);
        q.setViewType("processing");
        b.setProcessingOrders(getWorkOrderProgress(q).getList());
        b.setRecentRecords(getRealtimeBroadcast(30));
        return b;
    }

    @Override
    public AppDashboardSummaryVO getAppSummary() {
        AppDashboardSummaryVO v = new AppDashboardSummaryVO();
        v.setPerformance(getPerformanceMetrics("today"));
        v.setTaskProgress(getTaskProgress("today", false).stream().limit(5).toList());
        v.setRealtimeBroadcast(getRealtimeBroadcast(12));
        return v;
    }

    @Override
    public AppDashboardHomeRespVO getAppWorkbenchHome(Long userId, boolean canApprove) {
        AppDashboardHomeRespVO vo = new AppDashboardHomeRespVO();
        Long myTaskCnt = mesAppApiMapper.countMyUnfinishedTasks(userId);
        vo.setMyTaskCount(myTaskCnt != null ? myTaskCnt : 0L);
        vo.setTodayRecordCount(nzLong(mesAppApiMapper.countTodayRecordsForUser(userId)));
        vo.setTodayGoodQty(nz(mesAppApiMapper.sumTodayGoodQtyForUser(userId)));
        vo.setTodayWage(nz(mesAppApiMapper.sumTodayWageForUser(userId)));
        if (canApprove) {
            Long p = mesAppApiMapper.countPendingApproveRecords();
            vo.setPendingApproveCount(p != null ? p : 0L);
        } else {
            vo.setPendingApproveCount(0L);
        }
        List<WorkOrderDO> recent = mesAppApiMapper.selectRecentProcessingWorkOrdersForUser(userId, 3);
        vo.setRecentOrders(recent.stream().map(this::toAppRecentWorkOrder).toList());
        return vo;
    }

    private AppRecentWorkOrderVO toAppRecentWorkOrder(WorkOrderDO o) {
        AppRecentWorkOrderVO v = new AppRecentWorkOrderVO();
        v.setWorkOrderId(o.getId());
        v.setOrderNo(o.getOrderNo());
        v.setProductName(o.getProductName());
        v.setProductSpec(null);
        v.setPlanQty(o.getPlanQty());
        v.setGoodQty(o.getGoodQty());
        BigDecimal plan = o.getPlanQty() == null ? BigDecimal.ZERO : o.getPlanQty();
        BigDecimal good = o.getGoodQty() == null ? BigDecimal.ZERO : o.getGoodQty();
        if (plan.compareTo(BigDecimal.ZERO) > 0) {
            v.setProgressPercent(good.multiply(BigDecimal.valueOf(100))
                    .divide(plan, 2, RoundingMode.HALF_UP));
        } else {
            v.setProgressPercent(BigDecimal.ZERO);
        }
        return v;
    }

    private static long nzLong(Long v) {
        return v == null ? 0L : v;
    }

}
