package cn.c2p.mes.module.backend.controller.admin.workcontract.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 轻MES-电子合同分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WorkContractPageReqVO extends PageParam {

    @Schema(description = "用户ID (关联 backend_user_info.id)", example = "28289")
    private Long userId;

    @Schema(description = "企业ID", example = "1171")
    private Long deptId;

    @Schema(description = "关联任务ID (若是框架协议可为空)", example = "12508")
    private Long taskId;

    @Schema(description = "法大大合同编号", example = "22718")
    private String fadadaContractId;

    @Schema(description = "合同PDF下载/查看地址", example = "https://www.iocoder.cn")
    private String downloadUrl;

    @Schema(description = "状态: 0-待签署, 1-签署中, 2-已签署, 3-拒签/失效", example = "2")
    private Integer status;

    @Schema(description = "签署时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] signTime;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}