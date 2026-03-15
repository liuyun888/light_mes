package cn.c2p.mes.module.mes.controller.admin.procedure.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 工序定义 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ProcedureRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "29066")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "工序名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "李四")
    @ExcelProperty("工序名称")
    private String name;

    @Schema(description = "计价方式：1计件 2计时 3混合", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("计价方式：1计件 2计时 3混合")
    private Integer pricingType;

    @Schema(description = "报工数配比，默认1.00，如0.5表示报工2个等于良品1个", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("报工数配比，默认1.00，如0.5表示报工2个等于良品1个")
    private BigDecimal reportRatio;

    @Schema(description = "报工权限用户ID列表 JSON Array<Long>")
    @ExcelProperty("报工权限用户ID列表 JSON Array<Long>")
    private String allowedUsers;

    @Schema(description = "关联不良品项ID列表 JSON Array<Long>")
    @ExcelProperty("关联不良品项ID列表 JSON Array<Long>")
    private String defectItemIds;

    @Schema(description = "采集数据字段配置 JSON Array<CollectFieldVO>")
    @ExcelProperty("采集数据字段配置 JSON Array<CollectFieldVO>")
    private String collectFields;

    @Schema(description = "作业指导书，HTML富文本内容")
    @ExcelProperty("作业指导书，HTML富文本内容")
    private String guideContent;

    @Schema(description = "作业指导图片URL列表 JSON Array<String>")
    @ExcelProperty("作业指导图片URL列表 JSON Array<String>")
    private String guideImages;

    @Schema(description = "备注", example = "你说的对")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}