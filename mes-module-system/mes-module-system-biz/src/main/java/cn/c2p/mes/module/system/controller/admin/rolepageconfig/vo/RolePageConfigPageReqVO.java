package cn.c2p.mes.module.system.controller.admin.rolepageconfig.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 角色页面配置分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class RolePageConfigPageReqVO extends PageParam {

    @Schema(description = "角色ID", example = "11031")
    private Long roleId;

    @Schema(description = "页面路由")
    private String pageRoute;

    @Schema(description = "列表展示字段集(JSON格式存储字段名数组)")
    private String displayColumns;

    @Schema(description = "搜索条件字段集(JSON格式存储字段名数组)")
    private String searchColumns;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}