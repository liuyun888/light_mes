package cn.c2p.mes.module.backend.controller.admin.member.vo.worktask;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "会员端 - 任务大厅 Response VO")
@Data
public class MemberWorkTaskRespVO {

    @Schema(description = "任务ID")
    private Long id;

    @Schema(description = "发布企业ID")
    private Long deptId;

    @Schema(description = "发布企业名称")
    private String deptName;

    @Schema(description = "任务标题")
    private String title;

    @Schema(description = "任务详情/描述")
    private String content;

    @Schema(description = "单价(元)")
    private BigDecimal price;

    @Schema(description = "总数量(人次)")
    private Integer totalNum;

    @Schema(description = "已领取数量")
    private Integer receivedNum;

    @Schema(description = "状态: 0-草稿, 1-已发布, 2-已结束, 3-已关闭")
    private Integer status;

    @Schema(description = "截止时间")
    private LocalDateTime deadlineTime;

    @Schema(description = "是否已签约，true-可领取，false-需先去签约")
    private Boolean isSigned;

    @Schema(description = "当前用户是否已领取该任务")
    private Boolean received;

    @Schema(description = "当前用户该任务的工单状态，仅 received=true 时有值：1-待执行 2-待审核")
    private Integer orderStatus;

    @Schema(description = "税后佣金(元)，按个税配置计算，用于小程序展示")
    private BigDecimal realAmount;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
