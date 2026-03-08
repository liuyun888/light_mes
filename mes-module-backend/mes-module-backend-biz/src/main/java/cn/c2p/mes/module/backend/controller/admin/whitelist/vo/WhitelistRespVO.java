package cn.c2p.mes.module.backend.controller.admin.whitelist.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - ip白名单 Response VO")
@Data
@ExcelIgnoreUnannotated
public class WhitelistRespVO {

    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED, example = "14960")
    @ExcelProperty("id")
    private Long id;

    @Schema(description = "ip", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("ip")
    private String ip;

    @Schema(description = "加密后的ip", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("加密后的ip")
    private String secretKey;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}