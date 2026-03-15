package cn.c2p.mes.module.mes.controller.admin.operationlog.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 操作日志（工单/任务/报工/库存变更记录）分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class OperationLogPageReqVO extends PageParam {

    @Schema(description = "业务类型：1工单 2任务 3报工 4入库 5出库", example = "2")
    private Integer bizType;

    @Schema(description = "业务对象ID", example = "7069")
    private Long bizId;

    @Schema(description = "业务对象编号（快照，如工单编号）")
    private String bizNo;

    @Schema(description = "操作类型：CREATE/UPDATE/DELETE/START/FINISH/CANCEL/APPROVE/REJECT等", example = "1")
    private String opType;

    @Schema(description = "操作人用户ID", example = "17348")
    private Long opUserId;

    @Schema(description = "操作人姓名（快照）", example = "liuyk")
    private String opUserName;

    @Schema(description = "操作时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] opTime;

    @Schema(description = "操作内容描述（变更前后对比JSON）")
    private String opContent;

}