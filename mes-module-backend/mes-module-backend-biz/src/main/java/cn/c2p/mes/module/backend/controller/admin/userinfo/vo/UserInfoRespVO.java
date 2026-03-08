package cn.c2p.mes.module.backend.controller.admin.userinfo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 轻MES-人员信息 Response VO")
@Data
@ExcelIgnoreUnannotated
public class UserInfoRespVO {

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2457")
    @ExcelProperty("用户ID")
    private Long id;

    @Schema(description = "小程序id", requiredMode = Schema.RequiredMode.REQUIRED, example = "15809")
    @ExcelProperty("小程序id")
    private String openId;

    @Schema(description = "手机号(登录账号)", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("手机号(登录账号)")
    private String mobile;

    @Schema(description = "真实姓名", example = "李四")
    @ExcelProperty("真实姓名")
    private String realName;

    @Schema(description = "身份证号")
    @ExcelProperty("身份证号")
    private String idCardNumber;

    @Schema(description = "昵称", example = "张三")
    @ExcelProperty("昵称")
    private String nickname;

    @Schema(description = "头像")
    @ExcelProperty("头像")
    private String avatar;

    @Schema(description = "帐号状态: 0-正常, 1-禁用", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("帐号状态: 0-正常, 1-禁用")
    private Integer status;

    @Schema(description = "法大大客户ID (用于电子签)", example = "14545")
    @ExcelProperty("法大大客户ID (用于电子签)")
    private String fadadaCustomerId;

    @Schema(description = "银行卡号 (发薪用)")
    @ExcelProperty("银行卡号 (发薪用)")
    private String bankCardNo;

    @Schema(description = "所属银行名称", example = "张三")
    @ExcelProperty("所属银行名称")
    private String bankName;

    @Schema(description = "开户行支行名称")
    @ExcelProperty("开户行支行名称")
    private String openBank;

    @Schema(description = "是否人脸实名认证通过", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否人脸实名认证通过")
    private Boolean isFaceVerified;

    @Schema(description = "人脸模型ID/图片地址(用于比对)", example = "26541")
    @ExcelProperty("人脸模型ID/图片地址(用于比对)")
    private String faceModelId;

    @Schema(description = "合同文件URL（S3存储地址）")
    @ExcelProperty("合同文件URL")
    private String contractUrl;

    @Schema(description = "合同编号（电子签章平台）")
    @ExcelProperty("合同编号")
    private String contractNo;

    @Schema(description = "所属部门ID（关联 system_dept.id）")
    @ExcelProperty("所属部门ID")
    private Long deptId;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}