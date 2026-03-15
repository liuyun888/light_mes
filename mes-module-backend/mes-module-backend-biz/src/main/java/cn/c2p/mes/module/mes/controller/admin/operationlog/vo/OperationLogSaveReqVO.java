package cn.c2p.mes.module.mes.controller.admin.operationlog.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 操作日志（工单/任务/报工/库存变更记录）新增/修改 Request VO")
@Data
public class OperationLogSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "22011")
    private Long id;

    @Schema(description = "业务类型：1工单 2任务 3报工 4入库 5出库", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "业务类型：1工单 2任务 3报工 4入库 5出库不能为空")
    private Integer bizType;

    @Schema(description = "业务对象ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "7069")
    @NotNull(message = "业务对象ID不能为空")
    private Long bizId;

    @Schema(description = "业务对象编号（快照，如工单编号）")
    private String bizNo;

    @Schema(description = "操作类型：CREATE/UPDATE/DELETE/START/FINISH/CANCEL/APPROVE/REJECT等", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotEmpty(message = "操作类型：CREATE/UPDATE/DELETE/START/FINISH/CANCEL/APPROVE/REJECT等不能为空")
    private String opType;

    @Schema(description = "操作人用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "17348")
    @NotNull(message = "操作人用户ID不能为空")
    private Long opUserId;

    @Schema(description = "操作人姓名（快照）", requiredMode = Schema.RequiredMode.REQUIRED, example = "liuyk")
    @NotEmpty(message = "操作人姓名（快照）不能为空")
    private String opUserName;

    @Schema(description = "操作时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "操作时间不能为空")
    private LocalDateTime opTime;

    @Schema(description = "操作内容描述（变更前后对比JSON）")
    private String opContent;

}