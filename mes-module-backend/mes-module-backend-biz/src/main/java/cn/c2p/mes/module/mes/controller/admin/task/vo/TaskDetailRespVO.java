package cn.c2p.mes.module.mes.controller.admin.task.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 任务详情 Response VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class TaskDetailRespVO extends TaskRespVO {

    @Schema(description = "报工记录条数")
    private Long recordCount;
}
