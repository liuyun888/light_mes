package cn.c2p.mes.module.backend.controller.admin.adminuploadgroup.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 文件上传分组 Response VO")
@Data
@ExcelIgnoreUnannotated
public class AdminUploadGroupRespVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "9232")
    @ExcelProperty("主键")
    private Integer id;

    @Schema(description = "aid", example = "14787")
    @ExcelProperty("aid")
    private Integer aid;

    @Schema(description = "uid", example = "6988")
    @ExcelProperty("uid")
    private Integer uid;

    @Schema(description = "名称", example = "张三")
    @ExcelProperty("名称")
    private String name;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private Integer createtime;

    @Schema(description = "排序")
    @ExcelProperty("排序")
    private Integer sort;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}