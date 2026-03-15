package cn.c2p.mes.module.mes.dal.dataobject.wageconfig;

import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import java.math.BigDecimal;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 绩效工资配置（工价明细） DO
 *
 * @author QQ
 */
@TableName("mes_wage_config")
@KeySequence("mes_wage_config_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WageConfigDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 产品ID（维度含product时必填）
     */
    private Long productId;
    /**
     * 工序ID（维度含procedure时必填）
     */
    private Long procedureId;
    /**
     * 用户ID（维度含user时必填）
     */
    private Long userId;
    /**
     * 计价方式：1计件 2计时
     */
    private Integer pricingType;
    /**
     * 工资单价（元/件 或 元/小时）
     */
    private BigDecimal unitPrice;
    /**
     * 标准时产（个/小时），可为空
     */
    private BigDecimal stdQtyPerHour;
    /**
     * 标准工时（分钟/个），可为空
     */
    private BigDecimal stdMinutesPerItem;
    /**
     * 备注
     */
    private String remark;

}