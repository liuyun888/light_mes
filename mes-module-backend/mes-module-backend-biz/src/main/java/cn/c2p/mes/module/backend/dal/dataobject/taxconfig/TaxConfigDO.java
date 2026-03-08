package cn.c2p.mes.module.backend.dal.dataobject.taxconfig;

import lombok.*;

import java.time.LocalDate;
import java.util.*;
import java.math.BigDecimal;
import java.math.BigDecimal;
import java.math.BigDecimal;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 轻MES-个税配置 DO
 *
 * @author QQ
 */
@TableName("backend_tax_config")
@KeySequence("backend_tax_config_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaxConfigDO extends BaseDO {

    /**
     * 主键
     */
    @TableId
    private Long id;
    /**
     * 区间下限(含)
     */
    private BigDecimal minAmount;
    /**
     * 区间上限(不含, NULL表示无穷大)
     */
    private BigDecimal maxAmount;
    /**
     * 税率(%)
     */
    private BigDecimal taxRate;
    /**
     * 速算扣除数
     */
    private BigDecimal quickDeduction;
    /**
     * 可扣除费用(20%)
     */
    private BigDecimal deductibleExpense;
    /**
     * 累计减除费用（固定值5000，跨月则乘以月份数）
     */
    private BigDecimal cumulativeDeduction;
    /**
     * 生效日期
     */
    private LocalDate effectiveDate;

}