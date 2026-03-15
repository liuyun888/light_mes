package cn.c2p.mes.module.mes.controller.admin.filterscheme.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 筛选方案（APP端数据可见范围控制）新增/修改 Request VO")
@Data
public class FilterSchemeSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "27023")
    private Long id;

    @Schema(description = "方案名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotEmpty(message = "方案名称不能为空")
    private String name;

    @Schema(description = "业务类型：1工单 2任务 3报工", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "业务类型：1工单 2任务 3报工不能为空")
    private Integer bizType;

    @Schema(description = "使用范围：1全部人 2指定生产人员", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "使用范围：1全部人 2指定生产人员不能为空")
    private Integer scopeType;

    @Schema(description = "指定人员ID列表 JSON Array<Long>（scope_type=2时填写）")
    private String scopeUserIds;

    @Schema(description = "筛选条件 JSON Array<{field,op,value}>", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "筛选条件 JSON Array<{field,op,value}>不能为空")
    private String conditions;

}