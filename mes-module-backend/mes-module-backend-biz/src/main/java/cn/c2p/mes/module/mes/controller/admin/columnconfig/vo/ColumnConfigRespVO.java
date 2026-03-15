package cn.c2p.mes.module.mes.controller.admin.columnconfig.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 列配置（用户级别） Response VO")
@Data
@ExcelIgnoreUnannotated
public class ColumnConfigRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "21878")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "21614")
    @ExcelProperty("用户ID")
    private Long userId;

    @Schema(description = "页面编码，如：work_order_list / task_list", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("页面编码，如：work_order_list / task_list")
    private String pageCode;

    @Schema(description = "列配置 JSON Array，格式：[{field,label,visible,sort}]", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("列配置 JSON Array，格式：[{field,label,visible,sort}]")
    private String config;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}