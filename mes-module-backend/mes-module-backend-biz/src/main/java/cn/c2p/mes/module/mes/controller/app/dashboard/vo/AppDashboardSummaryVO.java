package cn.c2p.mes.module.mes.controller.app.dashboard.vo;

import cn.c2p.mes.module.mes.controller.admin.dashboard.vo.PerformanceMetricsVO;
import cn.c2p.mes.module.mes.controller.admin.dashboard.vo.RealtimeBroadcastVO;
import cn.c2p.mes.module.mes.controller.admin.dashboard.vo.TaskProgressVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "小程序首页看板摘要")
@Data
public class AppDashboardSummaryVO {

    private PerformanceMetricsVO performance;
    private List<TaskProgressVO> taskProgress;
    private List<RealtimeBroadcastVO> realtimeBroadcast;

}
