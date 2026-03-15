package cn.c2p.mes.module.mes.controller.admin.customfield.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 自定义字段配置（各模块扩展字段定义）分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CustomFieldPageReqVO extends PageParam {

    @Schema(description = "业务类型：1产品 2工序 3工单 4报工 5用户", example = "1")
    private Integer bizType;

    @Schema(description = "字段Key（英文，同租户同bizType下唯一，代码引用用）")
    private String fieldKey;

    @Schema(description = "字段显示名称", example = "王五")
    private String fieldName;

    @Schema(description = "字段类型：1文本 2数字 3时间 4拍照 5单选 6复选 7公式 8关联对象 9关联属性", example = "2")
    private Integer fieldType;

    @Schema(description = "是否必填：0否 1是")
    private Boolean required;

    @Schema(description = "选项列表（type=5/6时必填）JSON Array<String>")
    private String options;

    @Schema(description = "公式表达式（type=7时填写）")
    private String formula;

    @Schema(description = "关联对象业务类型（type=8时必填）", example = "1")
    private Integer refBizType;

    @Schema(description = "关联属性字段Key（type=9时必填）")
    private String refField;

    @Schema(description = "显示排序")
    private Integer sort;

    @Schema(description = "备注", example = "你说的对")
    private String remark;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}