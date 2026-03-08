package cn.c2p.mes.module.backend.controller.admin.worktask.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 轻MES-任务 Response VO")
@Data
@ExcelIgnoreUnannotated
public class WorkTaskRespVO {

    @Schema(description = "任务ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "23618")
    @ExcelProperty("任务ID")
    private Long id;

    @Schema(description = "发布企业ID (关联 system_dept.id)", requiredMode = Schema.RequiredMode.REQUIRED, example = "9362")
    @ExcelProperty("发布企业ID (关联 system_dept.id)")
    private Long deptId;

    @Schema(description = "任务标题", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("任务标题")
    private String title;

    @Schema(description = "任务详情/描述")
    @ExcelProperty("任务详情/描述")
    private String content;

    @Schema(description = "单价(元)", requiredMode = Schema.RequiredMode.REQUIRED, example = "30464")
    @ExcelProperty("单价(元)")
    private BigDecimal price;

    @Schema(description = "总数量(人次)", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("总数量(人次)")
    private Integer totalNum;

    @Schema(description = "已领取数量")
    @ExcelProperty("已领取数量")
    private Integer receivedNum;

    @Schema(description = "状态: 0-草稿, 1-已发布, 2-已结束, 3-已关闭", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("状态: 0-草稿, 1-已发布, 2-已结束, 3-已关闭")
    private Integer status;

    @Schema(description = "截止时间")
    @ExcelProperty("截止时间")
    private LocalDateTime deadlineTime;

    @Schema(description = "法大大合同模板ID", example = "30734")
    @ExcelProperty("法大大合同模板ID")
    private String contractTemplateId;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}