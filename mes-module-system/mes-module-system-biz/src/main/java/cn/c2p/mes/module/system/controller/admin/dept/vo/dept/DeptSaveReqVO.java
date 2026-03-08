package cn.c2p.mes.module.system.controller.admin.dept.vo.dept;

import cn.c2p.mes.framework.common.enums.CommonStatusEnum;
import cn.c2p.mes.framework.common.validation.InEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 部门创建/修改 Request VO")
@Data
public class DeptSaveReqVO {

    @Schema(description = "部门编号", example = "1024")
    private Long id;

    @Schema(description = "部门名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "青民")
    @NotBlank(message = "部门名称不能为空")
    @Size(max = 30, message = "部门名称长度不能超过 30 个字符")
    private String name;

    @Schema(description = "父部门 ID", example = "1024")
    private Long parentId;

    @Schema(description = "显示顺序", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "显示顺序不能为空")
    private Integer sort;

    @Schema(description = "负责人的用户编号", example = "2048")
    private Long leaderUserId;

    @Schema(description = "联系电话", example = "15601691000")
    @Size(max = 11, message = "联系电话长度不能超过11个字符")
    private String phone;

    @Schema(description = "邮箱", example = "mes@iocoder.cn")
    @Email(message = "邮箱格式不正确")
    @Size(max = 50, message = "邮箱长度不能超过 50 个字符")
    private String email;

    @Schema(description = "状态,见 CommonStatusEnum 枚举", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    @InEnum(value = CommonStatusEnum.class, message = "修改状态必须是 {value}")
    private Integer status;

    @Schema(description = "aid", example = "22576")
    private Integer aid;

    @Schema(description = "机构简称", requiredMode = Schema.RequiredMode.REQUIRED, example = "李四")
    @NotEmpty(message = "机构简称不能为空")
    private String orgShortname;

    @Schema(description = "机构ID", requiredMode = Schema.RequiredMode.REQUIRED)
//    @NotEmpty(message = "机构ID不能为空")
    private String orgNum;

    @Schema(description = "机构代码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "机构代码不能为空")
    private String orgCode;

    @Schema(description = "是否停用")
    private Integer isNotused;

    @Schema(description = "机构类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotEmpty(message = "机构类型不能为空")
    private String orgType;

    @Schema(description = "机构地址", requiredMode = Schema.RequiredMode.REQUIRED)
//    @NotEmpty(message = "机构地址不能为空")
    private String orgAddress;

    @Schema(description = "所属地区", requiredMode = Schema.RequiredMode.REQUIRED)
//    @NotEmpty(message = "所属地区不能为空")
    private String orgArea;

    @Schema(description = "上级路径")
    private String orgPath;

    @Schema(description = "机构余额")
    private BigDecimal remainAmount;

    @Schema(description = "开户名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotEmpty(message = "开户名不能为空")
    private String cardName;

    @Schema(description = "卡号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "卡号不能为空")
    private String cardNumber;

    @Schema(description = "开户行", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @NotEmpty(message = "开户行不能为空")
    private String bankName;

    @Schema(description = "首页标题", requiredMode = Schema.RequiredMode.REQUIRED)
//    @NotEmpty(message = "首页标题不能为空")
    private String indexTitle;

    @Schema(description = "版权", requiredMode = Schema.RequiredMode.REQUIRED)
//    @NotEmpty(message = "版权不能为空")
    private String copyright;

    @Schema(description = "联系人", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
//    @NotEmpty(message = "联系人不能为空")
    private String contactName;

    @Schema(description = "联系电话", requiredMode = Schema.RequiredMode.REQUIRED)
//    @NotEmpty(message = "联系电话不能为空")
    private String contactPhone;

    @Schema(description = "备案号", requiredMode = Schema.RequiredMode.REQUIRED)
//    @NotEmpty(message = "备案号不能为空")
    private String beianNumber;

    @Schema(description = "省")
    private String orgProvince;

    @Schema(description = "市")
    private String orgCity;

    @Schema(description = "秘钥")
    private String appSecret;

    @Schema(description = "价值抵扣是否合并支付0否1是")
    private Boolean mergePay;

    @Schema(description = "授信额度", requiredMode = Schema.RequiredMode.REQUIRED)
//    @NotNull(message = "授信额度不能为空")
    private BigDecimal creditLimit;

    @Schema(description = "下发余额功能-机构余额")
    private BigDecimal institutionalBalance;

    @Schema(description = "余额是否每天返还二级机构")
    private Integer isReturn;

    @Schema(description = "授信期限")
    private Integer creditTerm;

    @Schema(description = "授信金额-财务统合表", requiredMode = Schema.RequiredMode.REQUIRED)
//    @NotNull(message = "授信金额-财务统合表不能为空")
    private BigDecimal creditAmount;

    @Schema(description = "利润点")
    private String profitPoints;

    @Schema(description = "余额预警限百分比", requiredMode = Schema.RequiredMode.REQUIRED)
//    @NotNull(message = "余额预警限百分比不能为空")
    private Integer alertPercentage;

    @Schema(description = "机构授信额度所剩余额", requiredMode = Schema.RequiredMode.REQUIRED)
//    @NotNull(message = "机构授信额度所剩余额不能为空")
    private BigDecimal creditBalance;

    @Schema(description = "启用授信余额", requiredMode = Schema.RequiredMode.REQUIRED)
//    @NotEmpty(message = "启用授信余额不能为空")
    private String enableCreditBalance;

    @Schema(description = "财务业务类型", example = "21066")
    private Integer businessTypeId;

    @Schema(description = "是否启用每月限额", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
//    @NotEmpty(message = "是否启用每月限额不能为空")
    private String monthlyLimitStatus;

    @Schema(description = "每月限额数额", requiredMode = Schema.RequiredMode.REQUIRED)
//    @NotNull(message = "每月限额数额不能为空")
    private BigDecimal monthlyLimitAmount;

    private BigDecimal costLimit;

    private Integer isCostLimit;

    private BigDecimal costLimitAmount;

    private String costLimitComparison;

    /**
     * 绑定域名
     */
    private String url;
}
