package cn.c2p.mes.module.system.controller.admin.user.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author liuyun
 */
@Schema(description = "用户个人信息")
@Data
public class UserPersonalInfoRespVO {

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "用户名")
    private String nickname;

    @Schema(description = "部门ID")
    private Long deptId;

    @Schema(description = "部门名称")
    private String deptName;

    @Schema(description = "机构余额")
    private BigDecimal institutionalBalance;

    @Schema(description = "财务业务类型ID")
    private Integer businessTypeId;

    @Schema(description = "财务业务类型名称")
    private String businessTypeName;
}
