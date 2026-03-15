package cn.c2p.mes.module.mes.controller.admin.wagerule.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 绩效工资匹配规则 Response VO")
@Data
@ExcelIgnoreUnannotated
public class WageRuleRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "3180")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "状态：0草稿 1执行中", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("状态：0草稿 1执行中")
    private Integer status;

    @Schema(description = "取数维度 JSON Array<String>，", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("取数维度 JSON Array<String>")
    private String dimensions;

    @Schema(description = "优先级组合 JSON Array<Array<String>>", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("优先级组合 JSON Array<Array<String>>")
    private String priority;

    @Schema(description = "备注", example = "随便")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}