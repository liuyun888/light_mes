package cn.c2p.mes.module.backend.controller.admin.operationlog.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 轻MES-业务操作日志分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class OperationLogPageReqVO extends PageParam {

    @Schema(description = "操作人ID (关联 backend_user_info.id 或 system_user.id)", example = "4184")
    private Long userId;

    @Schema(description = "用户类型: 1-C端工人, 2-B端管理员", example = "1")
    private Integer userType;

    @Schema(description = "模块名称 (如: 任务模块, 订单模块)")
    private String module;

    @Schema(description = "操作类型 (如: 领取, 提交, 审核)", example = "1")
    private String operateType;

    @Schema(description = "操作详细内容/备注")
    private String content;

    @Schema(description = "操作IP")
    private String ip;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}