package cn.c2p.mes.module.mes.controller.admin.customfield.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 自定义字段配置（各模块扩展字段定义） Response VO")
@Data
@ExcelIgnoreUnannotated
public class CustomFieldRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "11537")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "业务类型：1产品 2工序 3工单 4报工 5用户", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("业务类型：1产品 2工序 3工单 4报工 5用户")
    private Integer bizType;

    @Schema(description = "字段Key（英文，同租户同bizType下唯一，代码引用用）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("字段Key（英文，同租户同bizType下唯一，代码引用用）")
    private String fieldKey;

    @Schema(description = "字段显示名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @ExcelProperty("字段显示名称")
    private String fieldName;

    @Schema(description = "字段类型：1文本 2数字 3时间 4拍照 5单选 6复选 7公式 8关联对象 9关联属性", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("字段类型：1文本 2数字 3时间 4拍照 5单选 6复选 7公式 8关联对象 9关联属性")
    private Integer fieldType;

    @Schema(description = "是否必填：0否 1是", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否必填：0否 1是")
    private Boolean required;

    @Schema(description = "选项列表（type=5/6时必填）JSON Array<String>")
    @ExcelProperty("选项列表（type=5/6时必填）JSON Array<String>")
    private String options;

    @Schema(description = "公式表达式（type=7时填写）")
    @ExcelProperty("公式表达式（type=7时填写）")
    private String formula;

    @Schema(description = "关联对象业务类型（type=8时必填）", example = "1")
    @ExcelProperty("关联对象业务类型（type=8时必填）")
    private Integer refBizType;

    @Schema(description = "关联属性字段Key（type=9时必填）")
    @ExcelProperty("关联属性字段Key（type=9时必填）")
    private String refField;

    @Schema(description = "显示排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("显示排序")
    private Integer sort;

    @Schema(description = "备注", example = "你说的对")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}