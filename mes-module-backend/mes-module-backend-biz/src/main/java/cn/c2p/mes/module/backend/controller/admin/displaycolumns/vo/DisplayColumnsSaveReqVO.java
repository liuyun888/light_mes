package cn.c2p.mes.module.backend.controller.admin.displaycolumns.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 用户显示列设置新增/修改 Request VO")
@Data
public class DisplayColumnsSaveReqVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "20663")
    private Long id;

    @Schema(description = "页面api")
    private String apiKey;

    @Schema(description = "页面名称", example = "liuyk")
    private String apiName;

    @Schema(description = "json串")
    private String content;

}