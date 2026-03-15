package cn.c2p.mes.module.mes.controller.admin.customformconfig.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 自定义表单配置（功能开关） Response VO")
@Data
@ExcelIgnoreUnannotated
public class CustomFormConfigRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "108")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "表单类型：1销售订单 2生产计划 3装配工单", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("表单类型：1销售订单 2生产计划 3装配工单")
    private Integer formType;

    @Schema(description = "状态：0停用 1启用", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("状态：0停用 1启用")
    private Integer status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}