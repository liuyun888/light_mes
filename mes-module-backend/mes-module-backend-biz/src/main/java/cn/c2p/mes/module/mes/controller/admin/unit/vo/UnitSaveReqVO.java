package cn.c2p.mes.module.mes.controller.admin.unit.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 计量单位新增/修改 Request VO")
@Data
public class UnitSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "5166")
    private Long id;

    @Schema(description = "单位名称，如：个、件、米、公斤", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @NotEmpty(message = "单位名称，如：个、件、米、公斤不能为空")
    private String name;

    @Schema(description = "备注", example = "你说的对")
    private String remark;

}