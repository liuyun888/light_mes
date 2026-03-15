package cn.c2p.mes.module.mes.controller.admin.defectitem.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 不良品项 Response VO")
@Data
@ExcelIgnoreUnannotated
public class DefectItemRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "27780")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "不良品项名称，如：划伤、变形、尺寸超差", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @ExcelProperty("不良品项名称，如：划伤、变形、尺寸超差")
    private String name;

    @Schema(description = "备注", example = "你猜")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}