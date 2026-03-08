package cn.c2p.mes.module.backend.controller.admin.member.vo.worktask;

import cn.c2p.mes.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import jakarta.validation.constraints.NotBlank;

@Schema(description = "会员端 - 我的工单分页 Request VO（待完成任务 / 已完成任务）")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MemberWorkOrderPageReqVO extends PageParam {

    @Schema(description = "状态类型：pending-待完成(待执行+待审核)，completed-已完成", requiredMode = Schema.RequiredMode.REQUIRED, example = "pending")
    @NotBlank(message = "状态类型不能为空")
    private String status;
}
