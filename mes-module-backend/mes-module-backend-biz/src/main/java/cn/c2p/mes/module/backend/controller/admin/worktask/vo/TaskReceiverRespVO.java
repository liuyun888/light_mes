package cn.c2p.mes.module.backend.controller.admin.worktask.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 任务领取人 Response VO")
@Data
public class TaskReceiverRespVO {

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "真实姓名")
    private String realName;

    @Schema(description = "手机号")
    private String mobile;

    @Schema(description = "领取时间")
    private LocalDateTime receiveTime;
}
