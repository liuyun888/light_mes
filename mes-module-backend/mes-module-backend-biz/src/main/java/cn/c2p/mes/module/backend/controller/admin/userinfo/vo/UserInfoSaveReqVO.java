package cn.c2p.mes.module.backend.controller.admin.userinfo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 轻MES-人员信息新增/修改 Request VO")
@Data
public class UserInfoSaveReqVO {

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2457")
    private Long id;

    @Schema(description = "小程序id", requiredMode = Schema.RequiredMode.REQUIRED, example = "15809")
    @NotEmpty(message = "小程序id不能为空")
    private String openId;

    @Schema(description = "手机号(登录账号)", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "手机号(登录账号)不能为空")
    private String mobile;

    @Schema(description = "真实姓名", example = "李四")
    private String realName;

    @Schema(description = "身份证号")
    private String idCardNumber;

    @Schema(description = "昵称", example = "张三")
    private String nickname;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "帐号状态: 0-正常, 1-禁用", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "帐号状态: 0-正常, 1-禁用不能为空")
    private Integer status;

    @Schema(description = "法大大客户ID (用于电子签)", example = "14545")
    private String fadadaCustomerId;

    @Schema(description = "银行卡号 (发薪用)")
    private String bankCardNo;

    @Schema(description = "所属银行名称", example = "张三")
    private String bankName;

    @Schema(description = "开户行支行名称")
    private String openBank;

    @Schema(description = "是否人脸实名认证通过", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否人脸实名认证通过不能为空")
    private Boolean isFaceVerified;

    @Schema(description = "人脸模型ID/图片地址(用于比对)", example = "26541")
    private String faceModelId;

    @Schema(description = "合同文件URL（S3存储地址）")
    private String contractUrl;

    @Schema(description = "合同编号（电子签章平台）")
    private String contractNo;

    @Schema(description = "所属部门ID（关联 system_dept.id）")
    private Long deptId;

}