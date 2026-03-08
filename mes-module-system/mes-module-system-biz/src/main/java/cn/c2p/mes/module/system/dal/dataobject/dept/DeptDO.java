package cn.c2p.mes.module.system.dal.dataobject.dept;

import cn.c2p.mes.framework.common.enums.CommonStatusEnum;
import cn.c2p.mes.framework.tenant.core.db.TenantBaseDO;
import cn.c2p.mes.module.system.dal.dataobject.user.AdminUserDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 部门表
 *
 * @author ruoyi
 * @author lyk
 */
@TableName("system_dept")
@KeySequence("system_dept_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
public class DeptDO extends TenantBaseDO {

    public static final Long PARENT_ID_ROOT = 0L;
    public static final Long PARENT_QINGMIN_ID_ROOT = 1L;

    /**
     * 部门ID
     */
    @TableId
    private Long id;
    /**
     * 部门名称
     */
    private String name;
    /**
     * 父部门ID
     *
     * 关联 {@link #id}
     */
    private Long parentId;
    /**
     * 显示顺序
     */
    private Integer sort;
    /**
     * 负责人
     *
     * 关联 {@link AdminUserDO#getId()}
     */
    private Long leaderUserId;
    /**
     * 联系电话
     */
    private String phone;
    /**
     * 邮箱
     */
    private String email;
    /**
     * 部门状态
     *
     * 枚举 {@link CommonStatusEnum}
     */
    private Integer status;
    /**
     * aid
     */
    private Integer aid;
    /**
     * 机构简称
     */
    private String orgShortname;
    /**
     * 机构ID
     */
    private String orgNum;
    /**
     * 机构代码
     */
    private String orgCode;
    /**
     * 是否停用
     */
    private Integer isNotused;
    /**
     * 机构类型
     */
    private String orgType;
    /**
     * 机构地址
     */
    private String orgAddress;
    /**
     * 所属地区
     */
    private String orgArea;
    /**
     * 上级路径
     */
    private String orgPath;
    /**
     * 机构余额
     */
    private BigDecimal remainAmount;
    /**
     * 开户名
     */
    private String cardName;
    /**
     * 卡号
     */
    private String cardNumber;
    /**
     * 开户行
     */
    private String bankName;
    /**
     * 首页标题
     */
    private String indexTitle;
    /**
     * 版权
     */
    private String copyright;
    /**
     * 联系人
     */
    private String contactName;
    /**
     * 联系电话
     */
    private String contactPhone;
    /**
     * 备案号
     */
    private String beianNumber;
    /**
     * 省
     */
    private String orgProvince;
    /**
     * 市
     */
    private String orgCity;
    /**
     * 秘钥
     */
    private String appSecret;
    /**
     * 价值抵扣是否合并支付0否1是
     */
    private Boolean mergePay;
    /**
     * 授信额度
     */
    private BigDecimal creditLimit;
    /**
     * 下发余额功能-机构余额
     */
    private BigDecimal institutionalBalance;
    /**
     * 余额是否每天返还二级机构
     */
    private Integer isReturn;
    /**
     * 授信期限
     */
    private Integer creditTerm;
    /**
     * 授信金额-财务统合表
     */
    private BigDecimal creditAmount;
    /**
     * 利润点
     */
    private String profitPoints;
    /**
     * 余额预警限百分比
     */
    private Integer alertPercentage;
    /**
     * 机构授信额度所剩余额
     */
    private BigDecimal creditBalance;
    /**
     * 启用授信余额
     */
    private String enableCreditBalance;
    /**
     * 财务业务类型
     */
    private Integer businessTypeId;
    /**
     * 是否启用每月限额
     */
    private String monthlyLimitStatus;
    /**
     * 每月限额数额
     */
    private BigDecimal monthlyLimitAmount;
    /**
     * 上级机构
     */
    private String parentOrgId;
    /**
     * 机构部门标识 0-机构 1-部门
     */
    private Integer orgDeptFlag;

    private BigDecimal costLimit;

    private Integer isCostLimit;


    /**
     * 权益金额校验限制值 （用于手机号信息校验）
     * 用于校验 policy.getRightAmount() 的阈值
     * 示例：如果设置为500，配合 costLimitComparison 可实现各种校验规则
     * 默认值：500
     */
    private BigDecimal costLimitAmount;

    /**
     * 权益金额校验比较关系
     * 存储 AmountComparisonEnum 的编码（GT、GTE、EQ、LTE、LT）
     * 示例值：
     *  - "LTE": 表示 policy.getRightAmount() <= costLimitAmount 时触发
     *  - "LT": 表示 policy.getRightAmount() < costLimitAmount 时触发
     * 默认值：LTE
     */
    private String costLimitComparison;
    /**
     * 绑定域名
     */
    private String url;
}
