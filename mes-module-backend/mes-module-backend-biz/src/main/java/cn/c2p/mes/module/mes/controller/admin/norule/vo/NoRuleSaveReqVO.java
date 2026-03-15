package cn.c2p.mes.module.mes.controller.admin.norule.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 编号规则配置新增/修改 Request VO")
@Data
public class NoRuleSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "10777")
    private Long id;

    @Schema(description = "业务类型：work_order / inbound / outbound / product等", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotEmpty(message = "业务类型：work_order / inbound / outbound / product等不能为空")
    private String bizType;

    @Schema(description = "编号前缀，如 WO / IN / OUT")
    private String prefix;

    @Schema(description = "是否包含日期：0否 1是", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否包含日期：0否 1是不能为空")
    private Boolean hasDate;

    @Schema(description = "日期格式，如 yyyyMMdd / yyyyMM")
    private String dateFormat;

    @Schema(description = "流水号长度（4位=0001-9999）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "流水号长度（4位=0001-9999）不能为空")
    private Integer seqLength;

    @Schema(description = "流水号重置周期：daily（每日）/ monthly（每月）/ never（永不）")
    private String seqReset;

    @Schema(description = "预览示例（展示用，系统自动计算填充）")
    private String preview;

}