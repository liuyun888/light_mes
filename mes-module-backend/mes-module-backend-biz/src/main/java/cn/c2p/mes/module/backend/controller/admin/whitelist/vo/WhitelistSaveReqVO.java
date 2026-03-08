package cn.c2p.mes.module.backend.controller.admin.whitelist.vo;

import com.mzt.logapi.starter.annotation.DiffLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

/**
 * @author A
 */
@Schema(description = "管理后台 - ip白名单新增/修改 Request VO")
@Data
public class WhitelistSaveReqVO {

    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED, example = "14960")
    private Long id;

    @Schema(description = "ip", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "ip不能为空")
    @DiffLogField(name = "ip")
    private String ip;


}