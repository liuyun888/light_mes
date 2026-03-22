package cn.c2p.mes.module.mes.controller.app.task.vo;

import cn.c2p.mes.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "用户 App - 我的任务分页查询")
@Data
@EqualsAndHashCode(callSuper = true)
public class AppMyTaskPageReqVO extends PageParam {

    @Schema(description = "任务状态：0未开始 1执行中 2已结束")
    private Integer status;

    @Schema(description = "工序名称模糊")
    private String procedureName;
}
