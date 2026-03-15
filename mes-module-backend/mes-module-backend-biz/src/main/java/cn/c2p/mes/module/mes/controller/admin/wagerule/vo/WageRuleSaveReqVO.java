package cn.c2p.mes.module.mes.controller.admin.wagerule.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 绩效工资匹配规则新增/修改 Request VO")
@Data
public class WageRuleSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "3180")
    private Long id;

    @Schema(description = "状态：0草稿 1执行中", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "状态：0草稿 1执行中不能为空")
    private Integer status;

    @Schema(description = "取数维度 JSON Array<String>", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "取数维度 JSON Array<String>")
    private String dimensions;

    @Schema(description = "优先级组合 JSON Array<Array<String>>", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "优先级组合 JSON Array<Array<String>>")
    private String priority;

    @Schema(description = "备注", example = "随便")
    private String remark;

}