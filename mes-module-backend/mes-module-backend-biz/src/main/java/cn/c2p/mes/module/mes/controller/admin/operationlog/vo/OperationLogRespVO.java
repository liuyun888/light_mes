package cn.c2p.mes.module.mes.controller.admin.operationlog.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 操作日志（工单/任务/报工/库存变更记录） Response VO")
@Data
@ExcelIgnoreUnannotated
public class OperationLogRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "22011")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "业务类型：1工单 2任务 3报工 4入库 5出库", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("业务类型：1工单 2任务 3报工 4入库 5出库")
    private Integer bizType;

    @Schema(description = "业务对象ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "7069")
    @ExcelProperty("业务对象ID")
    private Long bizId;

    @Schema(description = "业务对象编号（快照，如工单编号）")
    @ExcelProperty("业务对象编号（快照，如工单编号）")
    private String bizNo;

    @Schema(description = "操作类型：CREATE/UPDATE/DELETE/START/FINISH/CANCEL/APPROVE/REJECT等", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("操作类型：CREATE/UPDATE/DELETE/START/FINISH/CANCEL/APPROVE/REJECT等")
    private String opType;

    @Schema(description = "操作人用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "17348")
    @ExcelProperty("操作人用户ID")
    private Long opUserId;

    @Schema(description = "操作人姓名（快照）", requiredMode = Schema.RequiredMode.REQUIRED, example = "liuyk")
    @ExcelProperty("操作人姓名（快照）")
    private String opUserName;

    @Schema(description = "操作时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("操作时间")
    private LocalDateTime opTime;

    @Schema(description = "操作内容描述（变更前后对比JSON）")
    @ExcelProperty("操作内容描述（变更前后对比JSON）")
    private String opContent;

}