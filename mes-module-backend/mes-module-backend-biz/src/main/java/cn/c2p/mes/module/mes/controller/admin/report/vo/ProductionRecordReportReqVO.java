package cn.c2p.mes.module.mes.controller.admin.report.vo;

import cn.c2p.mes.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Data
@EqualsAndHashCode(callSuper = true)
public class ProductionRecordReportReqVO extends PageParam {

    @Schema(description = "today / month / all")
    private String subType = "all";

    @Schema(description = "自定义报工时间（subType=all 时使用）")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    private Long workOrderId;
    private String workOrderNo;
    private Integer workOrderStatus;
    private Long userId;
    private Long procedureId;

}
