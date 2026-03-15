package cn.c2p.mes.module.mes.controller.admin.filterscheme.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 筛选方案（APP端数据可见范围控制） Response VO")
@Data
@ExcelIgnoreUnannotated
public class FilterSchemeRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "27023")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "方案名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @ExcelProperty("方案名称")
    private String name;

    @Schema(description = "业务类型：1工单 2任务 3报工", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("业务类型：1工单 2任务 3报工")
    private Integer bizType;

    @Schema(description = "使用范围：1全部人 2指定生产人员", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("使用范围：1全部人 2指定生产人员")
    private Integer scopeType;

    @Schema(description = "指定人员ID列表 JSON Array<Long>（scope_type=2时填写）")
    @ExcelProperty("指定人员ID列表 JSON Array<Long>（scope_type=2时填写）")
    private String scopeUserIds;

    @Schema(description = "筛选条件 JSON Array<{field,op,value}>", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("筛选条件 JSON Array<{field,op,value}>")
    private String conditions;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}