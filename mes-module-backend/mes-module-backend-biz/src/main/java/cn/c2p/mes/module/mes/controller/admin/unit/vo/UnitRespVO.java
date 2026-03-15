package cn.c2p.mes.module.mes.controller.admin.unit.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 计量单位 Response VO")
@Data
@ExcelIgnoreUnannotated
public class UnitRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "5166")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "单位名称，如：个、件、米、公斤", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @ExcelProperty("单位名称，如：个、件、米、公斤")
    private String name;

    @Schema(description = "备注", example = "你说的对")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}