package cn.c2p.mes.module.system.controller.admin.dept.vo.dept;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fhs.core.trans.anno.Trans;
import com.fhs.core.trans.constant.TransType;
import com.fhs.core.trans.vo.VO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 部门信息 Response VO")
@Data
public class DeptRespVO implements VO {

    @Schema(description = "部门编号", example = "1024")
    private Long id;

    @Schema(description = "部门名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "青民")
    private String name;

    @Schema(description = "父部门 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "3159")
    @Trans(type = TransType.SIMPLE, targetClassName = "cn.c2p.mes.module.system.dal.dataobject.dept.DeptDO", fields = "name", ref = "parentName")
    @ExcelProperty("父部门 ID")
    private Integer parentId;

    @Schema(description = "父部门名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "3159")
    @ExcelProperty("父部门名称")
    private String parentName;

    @Schema(description = "显示顺序", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Integer sort;

    @Schema(description = "负责人的用户编号", example = "2048")
    @Trans(type = TransType.SIMPLE, targetClassName = "cn.c2p.mes.module.system.dal.dataobject.user.AdminUserDO",
            fields = "nickname", ref = "leaderUserName")
    private Long leaderUserId;

    private String leaderUserName;

    @Schema(description = "联系电话", example = "15601691000")
    private String phone;

    @Schema(description = "邮箱", example = "mes@iocoder.cn")
    private String email;

    @Schema(description = "状态,见 CommonStatusEnum 枚举", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED, example = "时间戳格式")
    private LocalDateTime createTime;

    @Schema(description = "aid", example = "22576")
    private Integer aid;

    @Schema(description = "机构简称", requiredMode = Schema.RequiredMode.REQUIRED, example = "李四")
    @ExcelProperty("机构简称")
    private String orgShortname;

    @Schema(description = "机构ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("机构ID")
    private String orgNum;

    @Schema(description = "机构代码", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("机构代码")
    private String orgCode;

    @Schema(description = "是否停用")
    @ExcelProperty("是否停用")
    private Integer isNotused;

    @Schema(description = "机构类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("机构类型")
    private String orgType;

    @Schema(description = "机构地址", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("机构地址")
    private String orgAddress;

    @Schema(description = "所属地区", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("所属地区")
    private String orgArea;

    @Schema(description = "上级路径")
    @ExcelProperty("上级路径")
    private String orgPath;

    @Schema(description = "机构余额")
    @ExcelProperty("机构余额")
    private BigDecimal remainAmount;

    @Schema(description = "开户名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @ExcelProperty("开户名")
    private String cardName;

    @Schema(description = "卡号", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("卡号")
    private String cardNumber;

    @Schema(description = "开户行", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @ExcelProperty("开户行")
    private String bankName;

    @Schema(description = "首页标题", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("首页标题")
    private String indexTitle;

    @Schema(description = "版权", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("版权")
    private String copyright;

    @Schema(description = "联系人", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @ExcelProperty("联系人")
    private String contactName;

    @Schema(description = "联系电话", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("联系电话")
    private String contactPhone;

    @Schema(description = "备案号", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("备案号")
    private String beianNumber;

    @Schema(description = "省")
    @ExcelProperty("省")
    private String orgProvince;

    @Schema(description = "市")
    @ExcelProperty("市")
    private String orgCity;

    @Schema(description = "秘钥")
    @ExcelProperty("秘钥")
    private String appSecret;

    @Schema(description = "价值抵扣是否合并支付0否1是")
    @ExcelProperty("价值抵扣是否合并支付0否1是")
    private Boolean mergePay;

    @Schema(description = "授信额度", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("授信额度")
    private BigDecimal creditLimit;

    @Schema(description = "下发余额功能-机构余额")
    @ExcelProperty("下发余额功能-机构余额")
    private BigDecimal institutionalBalance;

    @Schema(description = "余额是否每天返还二级机构")
    @ExcelProperty("余额是否每天返还二级机构")
    private Integer isReturn;

    @Schema(description = "授信期限")
    @ExcelProperty("授信期限")
    private Integer creditTerm;

    @Schema(description = "授信金额-财务统合表", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("授信金额-财务统合表")
    private BigDecimal creditAmount;

    @Schema(description = "利润点")
    @ExcelProperty("利润点")
    private String profitPoints;

    @Schema(description = "余额预警限百分比", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("余额预警限百分比")
    private Integer alertPercentage;

    @Schema(description = "机构授信额度所剩余额", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("机构授信额度所剩余额")
    private BigDecimal creditBalance;

    @Schema(description = "启用授信余额", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("启用授信余额")
    private String enableCreditBalance;

    @Schema(description = "财务业务类型", example = "21066")
    @ExcelProperty("财务业务类型")
    private Integer businessTypeId;

    @Schema(description = "是否启用每月限额", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("是否启用每月限额")
    private String monthlyLimitStatus;

    @Schema(description = "每月限额数额", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("每月限额数额")
    private BigDecimal monthlyLimitAmount;


    @Schema(description = "上级机构", requiredMode = Schema.RequiredMode.REQUIRED, example = "3159")
    @Trans(type = TransType.SIMPLE, targetClassName = "cn.c2p.mes.module.system.dal.dataobject.dept.DeptDO", fields = "name", ref = "parentOrgName")
    @ExcelProperty("上级机构ID")
    private Integer parentOrgId;

    @Schema(description = "上级机构名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "3159")
    @ExcelProperty("上级机构名称")
    private String parentOrgName;

    private BigDecimal costLimit;

    private Integer isCostLimit;

    private BigDecimal costLimitAmount;

    private String costLimitComparison;

    /**
     * 绑定域名
     */
    private String url;

}
