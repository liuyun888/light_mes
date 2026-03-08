package cn.c2p.mes.module.system.controller.admin.dept.vo.dept;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author A
 */
@Schema(description = "管理后台 - 获得部门简称by域名 Response VO")
@Data
public class DeptNameVO {

    @Schema(description = "域名", example = "1024")
    private String url;


    @Schema(description = "部门简称", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private String deptName;


}
