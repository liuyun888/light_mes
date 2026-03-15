package cn.c2p.mes.module.mes.controller.admin.route.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 工艺路线新增/修改 Request VO")
@Data
public class RouteSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "22455")
    private Long id;

    @Schema(description = "工艺路线名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "李四")
    @NotEmpty(message = "工艺路线名称不能为空")
    private String name;

    @Schema(description = "备注", example = "你猜")
    private String remark;

}