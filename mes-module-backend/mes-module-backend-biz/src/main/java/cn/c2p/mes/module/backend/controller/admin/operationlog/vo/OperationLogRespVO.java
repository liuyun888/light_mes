package cn.c2p.mes.module.backend.controller.admin.operationlog.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 轻MES-业务操作日志 Response VO")
@Data
@ExcelIgnoreUnannotated
public class OperationLogRespVO {

    @Schema(description = "日志ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1948")
    @ExcelProperty("日志ID")
    private Long id;

    @Schema(description = "操作人ID (关联 backend_user_info.id 或 system_user.id)", requiredMode = Schema.RequiredMode.REQUIRED, example = "4184")
    @ExcelProperty("操作人ID (关联 backend_user_info.id 或 system_user.id)")
    private Long userId;

    @Schema(description = "用户类型: 1-C端工人, 2-B端管理员", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("用户类型: 1-C端工人, 2-B端管理员")
    private Integer userType;

    @Schema(description = "模块名称 (如: 任务模块, 订单模块)", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("模块名称 (如: 任务模块, 订单模块)")
    private String module;

    @Schema(description = "操作类型 (如: 领取, 提交, 审核)", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("操作类型 (如: 领取, 提交, 审核)")
    private String operateType;

    @Schema(description = "操作详细内容/备注")
    @ExcelProperty("操作详细内容/备注")
    private String content;

    @Schema(description = "操作IP")
    @ExcelProperty("操作IP")
    private String ip;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}