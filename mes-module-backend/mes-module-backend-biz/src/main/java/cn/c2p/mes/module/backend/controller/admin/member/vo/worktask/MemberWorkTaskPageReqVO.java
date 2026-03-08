package cn.c2p.mes.module.backend.controller.admin.member.vo.worktask;

import cn.c2p.mes.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "会员端 - 任务大厅分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MemberWorkTaskPageReqVO extends PageParam {

    @Schema(description = "任务标题")
    private String title;

    @Schema(description = "部门ID，不传则展示所有已发布任务")
    private Long deptId;
}
