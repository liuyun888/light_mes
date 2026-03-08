package cn.c2p.mes.module.backend.controller.admin.adminusergroup.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 保服管理员分组 Response VO")
@Data
@ExcelIgnoreUnannotated
public class AdminUserGroupRespVO {

    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED, example = "16303")
    @ExcelProperty("id")
    private Integer id;

    @Schema(description = "aid", example = "28560")
    @ExcelProperty("aid")
    private Integer aid;

    @Schema(description = "bid", example = "7330")
    @ExcelProperty("bid")
    private Integer bid;

    @Schema(description = "sort")
    @ExcelProperty("sort")
    private Integer sort;

    @Schema(description = "name", example = "张三")
    @ExcelProperty("name")
    private String name;

    @Schema(description = "status", example = "2")
    @ExcelProperty("status")
    private Boolean status;

    @Schema(description = "createtime")
    @ExcelProperty("createtime")
    private Integer createtime;

    @Schema(description = "remark", example = "你说的对")
    @ExcelProperty("remark")
    private String remark;

    @Schema(description = "auth_data")
    @ExcelProperty("auth_data")
    private String authData;

    @Schema(description = "wxauth_data")
    @ExcelProperty("wxauth_data")
    private String wxauthData;

    @Schema(description = "notice_auth_data")
    @ExcelProperty("notice_auth_data")
    private String noticeAuthData;

    @Schema(description = "hexiao_auth_data")
    @ExcelProperty("hexiao_auth_data")
    private String hexiaoAuthData;

    @Schema(description = "mdid", example = "769")
    @ExcelProperty("mdid")
    private Integer mdid;

    @Schema(description = "showtj")
    @ExcelProperty("showtj")
    private Boolean showtj;

    @Schema(description = "按钮审核权限")
    @ExcelProperty("按钮审核权限")
    private String buttonAuthData;

    @Schema(description = "是否开启复杂密码0否1是")
    @ExcelProperty("是否开启复杂密码0否1是")
    private Integer pwdComplex;

    @Schema(description = "是否开启数据加密")
    @ExcelProperty("是否开启数据加密")
    private Integer dataEncrypt;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}