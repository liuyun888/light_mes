package cn.c2p.mes.module.backend.controller.admin.adminuserdept.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 用户部门关系新增/修改 Request VO")
@Data
public class AdminUserDeptSaveReqVO {

    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED, example = "17248")
    private Integer id;

    @Schema(description = "userId", example = "25374")
    private Integer userId;

    @Schema(description = "deptId", example = "11267")
    private Integer deptId;

}