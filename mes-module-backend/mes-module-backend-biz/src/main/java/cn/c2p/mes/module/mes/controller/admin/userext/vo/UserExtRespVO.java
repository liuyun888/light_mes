package cn.c2p.mes.module.mes.controller.admin.userext.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - MES用户扩展信息（虚拟用户/权限覆盖） Response VO")
@Data
@ExcelIgnoreUnannotated
public class UserExtRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "5666")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "关联 system_user.id", requiredMode = Schema.RequiredMode.REQUIRED, example = "15615")
    @ExcelProperty("关联 system_user.id")
    private Long userId;

    @Schema(description = "是否虚拟用户：0否 1是（虚拟用户不可登录）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否虚拟用户：0否 1是（虚拟用户不可登录）")
    private Boolean isVirtual;

    @Schema(description = "小程序端权限JSON Array<String>（覆盖角色权限）")
    @ExcelProperty("小程序端权限JSON Array<String>（覆盖角色权限）")
    private String appPermissions;

    @Schema(description = "Web端权限JSON Array<String>（覆盖角色权限）")
    @ExcelProperty("Web端权限JSON Array<String>（覆盖角色权限）")
    private String webPermissions;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}