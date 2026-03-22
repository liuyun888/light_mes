package cn.c2p.mes.module.mes.controller.admin.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 首页看板聚合数据")
@Data
public class DashboardHomeRespVO {

    private PerformanceMetricsVO performance;
    private List<TaskProgressVO> taskProgress;
    private List<RealtimeBroadcastVO> realtimeBroadcast;
    private WorkOrderTabCountsVO workOrderTabCounts;

}
