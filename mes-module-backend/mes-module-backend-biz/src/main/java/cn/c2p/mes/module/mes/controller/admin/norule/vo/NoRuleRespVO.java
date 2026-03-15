package cn.c2p.mes.module.mes.controller.admin.norule.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 编号规则配置 Response VO")
@Data
@ExcelIgnoreUnannotated
public class NoRuleRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "10777")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "业务类型：work_order / inbound / outbound / product等", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("业务类型：work_order / inbound / outbound / product等")
    private String bizType;

    @Schema(description = "编号前缀，如 WO / IN / OUT")
    @ExcelProperty("编号前缀，如 WO / IN / OUT")
    private String prefix;

    @Schema(description = "是否包含日期：0否 1是", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否包含日期：0否 1是")
    private Boolean hasDate;

    @Schema(description = "日期格式，如 yyyyMMdd / yyyyMM")
    @ExcelProperty("日期格式，如 yyyyMMdd / yyyyMM")
    private String dateFormat;

    @Schema(description = "流水号长度（4位=0001-9999）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("流水号长度（4位=0001-9999）")
    private Integer seqLength;

    @Schema(description = "流水号重置周期：daily（每日）/ monthly（每月）/ never（永不）")
    @ExcelProperty("流水号重置周期：daily（每日）/ monthly（每月）/ never（永不）")
    private String seqReset;

    @Schema(description = "预览示例（展示用，系统自动计算填充）")
    @ExcelProperty("预览示例（展示用，系统自动计算填充）")
    private String preview;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}