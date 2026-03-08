package cn.c2p.mes.module.backend.controller.admin.member.vo.worktask;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "会员端 - 我的工单列表项 Response VO")
@Data
public class MemberWorkOrderRespVO {

    @Schema(description = "工单ID")
    private Long orderId;

    @Schema(description = "任务ID")
    private Long taskId;

    @Schema(description = "任务标题")
    private String taskTitle;

    @Schema(description = "工单状态: 1-待执行, 2-待审核, 4-已完成")
    private Integer orderStatus;

    @Schema(description = "完成时间（仅已完成时有值）")
    private LocalDateTime finishTime;

    @Schema(description = "应发金额(元)")
    private BigDecimal amount;

    @Schema(description = "税后佣金(元)，仅已完成时有值")
    private BigDecimal realAmount;
}
