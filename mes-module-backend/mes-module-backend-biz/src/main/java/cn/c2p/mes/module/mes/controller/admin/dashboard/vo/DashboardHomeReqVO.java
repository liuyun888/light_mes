package cn.c2p.mes.module.mes.controller.admin.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 首页看板聚合 Request VO")
@Data
public class DashboardHomeReqVO {

    @Schema(description = "任务进展时间范围：today / yesterday / month", example = "today")
    private String taskTimeRange = "today";

    @Schema(description = "任务进展是否包含未开始任务", example = "false")
    private Boolean taskIncludeNotStart = false;

}
