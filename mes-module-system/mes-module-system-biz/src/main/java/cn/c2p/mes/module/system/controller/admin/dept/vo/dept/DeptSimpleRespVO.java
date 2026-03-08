package cn.c2p.mes.module.system.controller.admin.dept.vo.dept;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 部门精简信息 Response VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeptSimpleRespVO {

    @Schema(description = "部门编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "部门名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "青民")
    private String name;

    @Schema(description = "父部门 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long parentId;

    @Schema(description = "部门Code", requiredMode = Schema.RequiredMode.REQUIRED, example = "青民")
    private String orgCode;

    @Schema(description = "机构ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "青民")
    private String orgNum;

    /**
     * 下发余额功能-机构余额
     */
    @Schema(description = "机构余额", requiredMode = Schema.RequiredMode.REQUIRED, example = "100.00")
    private BigDecimal institutionalBalance;

    /**
     * 卡号
     */
    @Schema(description = "卡号", requiredMode = Schema.RequiredMode.REQUIRED, example = "123")
    private String cardNumber;
}
