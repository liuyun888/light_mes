package cn.c2p.mes.module.mes.controller.admin.customformconfig.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 自定义表单配置（功能开关）新增/修改 Request VO")
@Data
public class CustomFormConfigSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "108")
    private Long id;

    @Schema(description = "表单类型：1销售订单 2生产计划 3装配工单", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "表单类型：1销售订单 2生产计划 3装配工单不能为空")
    private Integer formType;

    @Schema(description = "状态：0停用 1启用", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "状态：0停用 1启用不能为空")
    private Integer status;

}