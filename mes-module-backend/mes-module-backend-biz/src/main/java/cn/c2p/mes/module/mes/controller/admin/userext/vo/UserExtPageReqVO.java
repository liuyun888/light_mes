package cn.c2p.mes.module.mes.controller.admin.userext.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - MES用户扩展信息（虚拟用户/权限覆盖）分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class UserExtPageReqVO extends PageParam {

    @Schema(description = "关联 system_user.id", example = "15615")
    private Long userId;

    @Schema(description = "是否虚拟用户：0否 1是（虚拟用户不可登录）")
    private Boolean isVirtual;

    @Schema(description = "小程序端权限JSON Array<String>（覆盖角色权限）")
    private String appPermissions;

    @Schema(description = "Web端权限JSON Array<String>（覆盖角色权限）")
    private String webPermissions;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}