package cn.c2p.mes.module.mes.controller.admin.dashboard.vo;

import cn.c2p.mes.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "工单进度报表分页")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WorkOrderProgressReqVO extends PageParam {

    @Schema(description = "视图：not_start / processing / due_3days / overdue / overdue_done / today_done / month_done", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "viewType 不能为空")
    private String viewType;

}
