package cn.c2p.mes.module.backend.controller.admin.worktask.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 轻MES-任务新增/修改 Request VO")
@Data
public class WorkTaskSaveReqVO {

    @Schema(description = "任务ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "23618")
    private Long id;

    @Schema(description = "发布企业ID (关联 system_dept.id)，不传则自动绑定当前登录用户部门", example = "9362")
    private Long deptId;

    @Schema(description = "任务标题", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "任务标题不能为空")
    private String title;

    @Schema(description = "任务详情/描述")
    private String content;

    @Schema(description = "单价(元)", requiredMode = Schema.RequiredMode.REQUIRED, example = "30464")
    @NotNull(message = "单价(元)不能为空")
    private BigDecimal price;

    @Schema(description = "总数量(人次)", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "总数量(人次)不能为空")
    private Integer totalNum;

    @Schema(description = "状态: 0-草稿, 1-已发布, 2-已结束, 3-已关闭（新增固定为草稿，编辑不可修改，仅通过审核接口变更）", example = "0")
    private Integer status;

    @Schema(description = "截止时间")
    private LocalDateTime deadlineTime;

    @Schema(description = "法大大合同模板ID", example = "30734")
    private String contractTemplateId;

}