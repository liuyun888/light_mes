package cn.c2p.mes.module.backend.controller.admin.workcontract.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 轻MES-电子合同新增/修改 Request VO")
@Data
public class WorkContractSaveReqVO {

    @Schema(description = "合同ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "21073")
    private Long id;

    @Schema(description = "用户ID (关联 backend_user_info.id)", requiredMode = Schema.RequiredMode.REQUIRED, example = "28289")
    @NotNull(message = "用户ID (关联 backend_user_info.id)不能为空")
    private Long userId;

    @Schema(description = "企业ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1171")
    @NotNull(message = "企业ID不能为空")
    private Long deptId;

    @Schema(description = "关联任务ID (若是框架协议可为空)", example = "12508")
    private Long taskId;

    @Schema(description = "法大大合同编号", example = "22718")
    private String fadadaContractId;

    @Schema(description = "合同PDF下载/查看地址", example = "https://www.iocoder.cn")
    private String downloadUrl;

    @Schema(description = "状态: 0-待签署, 1-签署中, 2-已签署, 3-拒签/失效", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "状态: 0-待签署, 1-签署中, 2-已签署, 3-拒签/失效不能为空")
    private Integer status;

    @Schema(description = "签署时间")
    private LocalDateTime signTime;

}