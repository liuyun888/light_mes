package cn.c2p.mes.module.backend.controller.admin.workcontract.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 轻MES-电子合同 Response VO")
@Data
@ExcelIgnoreUnannotated
public class WorkContractRespVO {

    @Schema(description = "合同ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "21073")
    @ExcelProperty("合同ID")
    private Long id;

    @Schema(description = "用户ID (关联 backend_user_info.id)", requiredMode = Schema.RequiredMode.REQUIRED, example = "28289")
    @ExcelProperty("用户ID (关联 backend_user_info.id)")
    private Long userId;

    @Schema(description = "企业ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1171")
    @ExcelProperty("企业ID")
    private Long deptId;

    @Schema(description = "关联任务ID (若是框架协议可为空)", example = "12508")
    @ExcelProperty("关联任务ID (若是框架协议可为空)")
    private Long taskId;

    @Schema(description = "法大大合同编号", example = "22718")
    @ExcelProperty("法大大合同编号")
    private String fadadaContractId;

    @Schema(description = "合同PDF下载/查看地址", example = "https://www.iocoder.cn")
    @ExcelProperty("合同PDF下载/查看地址")
    private String downloadUrl;

    @Schema(description = "状态: 0-待签署, 1-签署中, 2-已签署, 3-拒签/失效", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("状态: 0-待签署, 1-签署中, 2-已签署, 3-拒签/失效")
    private Integer status;

    @Schema(description = "签署时间")
    @ExcelProperty("签署时间")
    private LocalDateTime signTime;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}