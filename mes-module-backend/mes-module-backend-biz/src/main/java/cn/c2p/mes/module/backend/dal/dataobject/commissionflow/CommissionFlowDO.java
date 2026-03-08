package cn.c2p.mes.module.backend.dal.dataobject.commissionflow;

import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 轻MES-佣金流水 DO
 *
 * @author QQ
 */
@TableName("backend_commission_flow")
@KeySequence("backend_commission_flow_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommissionFlowDO extends BaseDO {

    /**
     * 流水ID
     */
    @TableId
    private Long id;
    /**
     * 关联订单ID
     */
    private Long orderId;
    /**
     * 用户ID (关联 backend_user_info.id)
     */
    private Long userId;
    /**
     * 付款企业ID
     */
    private Long deptId;
    /**
     * 应发金额
     */
    private BigDecimal amount;
    /**
     * 个税金额（本期个税扣除额 = 累计应纳税额 - 上一期累计应纳税额）
     */
    private BigDecimal taxAmount;
    /**
     * 累计应纳税所得额 = 年度累计报酬*0.8 - 5000*月份
     */
    private BigDecimal cumulativeTaxableAmount;
    /**
     * 累计应纳税额 = 累计应纳税所得额*税率
     */
    private BigDecimal cumulativeTaxAmount;
    /**
     * 适用税率(%)
     */
    private BigDecimal taxRate;
    /**
     * 速算扣除数
     */
    private BigDecimal quickDeduction;
    /**
     * 实发金额
     */
    private BigDecimal realAmount;
    /**
     * 状态: 0-待同步, 1-处理中(已推保服), 2-发放成功, 3-发放失败, 4-同步失败
     */
    private Integer status;
    /**
     * 第三方(保服/银行)交易流水号
     */
    private String outTradeNo;
    /**
     * 发放批次号
     */
    private String batchNo;
    /**
     * 发放失败原因
     */
    private String failReason;
    /**
     * 本次同步使用的业务单号（每次同步唯一，用于保服查询）
     */
    private String sentBusinessNo;

}