package cn.c2p.mes.module.mes.controller.admin.procedure.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Schema(description = "管理后台 - 工序定义新增/修改 Request VO")
@Data
public class ProcedureSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "29066")
    private Long id;

    @Schema(description = "工序名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "李四")
    @NotEmpty(message = "工序名称不能为空")
    private String name;

    @Schema(description = "计价方式：1计件 2计时 3混合", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "计价方式：1计件 2计时 3混合不能为空")
    private Integer pricingType;

    @Schema(description = "报工数配比，默认1.00，如0.5表示报工2个等于良品1个", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "报工数配比，默认1.00，如0.5表示报工2个等于良品1个不能为空")
    private BigDecimal reportRatio;

    @Schema(description = "报工权限用户ID列表 JSON Array<Long>")
    private String allowedUsers;

    @Schema(description = "关联不良品项ID列表 JSON Array<Long>")
    private String defectItemIds;

    @Schema(description = "采集数据字段配置 JSON Array<CollectFieldVO>")
    private String collectFields;

    @Schema(description = "作业指导书，HTML富文本内容")
    private String guideContent;

    @Schema(description = "作业指导图片URL列表 JSON Array<String>")
    private String guideImages;

    @Schema(description = "备注", example = "你说的对")
    private String remark;

}