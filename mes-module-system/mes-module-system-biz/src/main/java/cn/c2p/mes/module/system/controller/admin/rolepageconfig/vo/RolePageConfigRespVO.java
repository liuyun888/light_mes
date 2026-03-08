package cn.c2p.mes.module.system.controller.admin.rolepageconfig.vo;

import com.fhs.core.trans.anno.Trans;
import com.fhs.core.trans.constant.TransType;
import com.fhs.core.trans.vo.VO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 角色页面配置 Response VO")
@Data
@ExcelIgnoreUnannotated
public class RolePageConfigRespVO implements VO {

    @Schema(description = "配置ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "6714")
    @ExcelProperty("配置ID")
    private Long id;

    @Schema(description = "角色ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "11031")
    @ExcelProperty("角色ID")
    @Trans(type = TransType.SIMPLE, targetClassName = "cn.c2p.mes.module.system.dal.dataobject.permission.RoleDO", fields = "name", ref = "roleName")
    private Long roleId;

    @Schema(description = "角色名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "3159")
    @ExcelProperty(value = "角色名称")
    private String roleName;

    @Schema(description = "页面路由", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("页面路由")
    private String pageRoute;

    @Schema(description = "列表展示字段集(JSON格式存储字段名数组)")
    @ExcelProperty("列表展示字段集(JSON格式存储字段名数组)")
    private String displayColumns;

    @Schema(description = "搜索条件字段集(JSON格式存储字段名数组)")
    @ExcelProperty("搜索条件字段集(JSON格式存储字段名数组)")
    private String searchColumns;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}