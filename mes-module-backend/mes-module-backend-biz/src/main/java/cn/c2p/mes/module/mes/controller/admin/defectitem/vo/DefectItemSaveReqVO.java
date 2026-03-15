package cn.c2p.mes.module.mes.controller.admin.defectitem.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 不良品项新增/修改 Request VO")
@Data
public class DefectItemSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "27780")
    private Long id;

    @Schema(description = "不良品项名称，如：划伤、变形、尺寸超差", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @NotEmpty(message = "不良品项名称，如：划伤、变形、尺寸超差不能为空")
    private String name;

    @Schema(description = "备注", example = "你猜")
    private String remark;

}