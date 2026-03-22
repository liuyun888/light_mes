package cn.c2p.mes.module.mes.controller.admin.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "工单进度 Tab 数量统计")
@Data
public class WorkOrderTabCountsVO {

    private Long notStart;
    private Long processing;
    private Long due3days;
    private Long overdue;
    private Long overdueDone;
    private Long todayDone;
    private Long monthDone;

}
