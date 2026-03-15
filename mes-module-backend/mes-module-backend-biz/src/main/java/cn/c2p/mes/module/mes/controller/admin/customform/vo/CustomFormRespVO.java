package cn.c2p.mes.module.mes.controller.admin.customform.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 自定义表单单据（批量工单来源） Response VO")
@Data
@ExcelIgnoreUnannotated
public class CustomFormRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "23564")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "表单类型：1销售订单 2生产计划 3装配工单", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("表单类型：1销售订单 2生产计划 3装配工单")
    private Integer formType;

    @Schema(description = "单据编号（租户内唯一）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("单据编号（租户内唯一）")
    private String formNo;

    @Schema(description = "状态：0草稿 1已提交", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("状态：0草稿 1已提交")
    private Integer status;

    @Schema(description = "备注", example = "随便")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}