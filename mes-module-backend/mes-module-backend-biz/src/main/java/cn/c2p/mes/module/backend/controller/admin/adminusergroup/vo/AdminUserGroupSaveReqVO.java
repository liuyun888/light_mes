package cn.c2p.mes.module.backend.controller.admin.adminusergroup.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 保服管理员分组新增/修改 Request VO")
@Data
public class AdminUserGroupSaveReqVO {

    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED, example = "16303")
    private Integer id;

    @Schema(description = "aid", example = "28560")
    private Integer aid;

    @Schema(description = "bid", example = "7330")
    private Integer bid;

    @Schema(description = "sort")
    private Integer sort;

    @Schema(description = "name", example = "张三")
    private String name;

    @Schema(description = "status", example = "2")
    private Boolean status;

    @Schema(description = "createtime")
    private Integer createtime;

    @Schema(description = "remark", example = "你说的对")
    private String remark;

    @Schema(description = "auth_data")
    private String authData;

    @Schema(description = "wxauth_data")
    private String wxauthData;

    @Schema(description = "notice_auth_data")
    private String noticeAuthData;

    @Schema(description = "hexiao_auth_data")
    private String hexiaoAuthData;

    @Schema(description = "mdid", example = "769")
    private Integer mdid;

    @Schema(description = "showtj")
    private Boolean showtj;

    @Schema(description = "按钮审核权限")
    private String buttonAuthData;

    @Schema(description = "是否开启复杂密码0否1是")
    private Integer pwdComplex;

    @Schema(description = "是否开启数据加密")
    private Integer dataEncrypt;

}