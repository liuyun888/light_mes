package cn.c2p.mes.module.backend.controller.admin.displaycolumns.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 用户显示列设置 Response VO")
@Data
@ExcelIgnoreUnannotated
public class DisplayColumnsRespVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "20663")
    @ExcelProperty("ID")
    private Long id;

    @Schema(description = "页面api")
    @ExcelProperty("页面api")
    private String apiKey;

    @Schema(description = "页面名称", example = "liuyk")
    @ExcelProperty("页面名称")
    private String apiName;

    @Schema(description = "json串")
    @ExcelProperty("json串")
    private String content;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}