package cn.c2p.mes.module.system.controller.admin.dept.vo.dept;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author A
 */
@Schema(description = "管理后台 - 部门信息 Response VO")
@Data
public class DeptLimitVO {

    @Schema(description = "部门编号", example = "1024")
    private Long id;


    @Schema(description = "是否启用每月限额", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("是否启用每月限额")
    private String monthlyLimitStatus;

    @Schema(description = "每月限额数额", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("每月限额数额")
    private BigDecimal monthlyLimitAmount;

}
