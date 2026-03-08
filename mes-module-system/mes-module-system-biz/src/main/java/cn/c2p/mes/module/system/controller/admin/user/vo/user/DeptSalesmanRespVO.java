package cn.c2p.mes.module.system.controller.admin.user.vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class DeptSalesmanRespVO {

    private Long id;

    @Schema(description = "登录名")
    private String username;

    @Schema(description = "姓名")
    private String realName;

    @Schema(description = "手机号")
    private String mobile;

    @Schema(description = "身份证号")
    private String idCard;
}
