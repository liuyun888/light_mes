package cn.c2p.mes.module.backend.controller.admin.adminuserdept.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 用户部门关系 Response VO")
@Data
@ExcelIgnoreUnannotated
public class AdminUserDeptRespVO {

    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED, example = "17248")
    @ExcelProperty("id")
    private Integer id;

    @Schema(description = "userId", example = "25374")
    @ExcelProperty("userId")
    private Integer userId;

    @Schema(description = "deptId", example = "11267")
    @ExcelProperty("deptId")
    private Integer deptId;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}