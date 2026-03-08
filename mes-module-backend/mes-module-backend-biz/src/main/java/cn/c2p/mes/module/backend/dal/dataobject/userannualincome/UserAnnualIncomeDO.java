package cn.c2p.mes.module.backend.dal.dataobject.userannualincome;

import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 轻MES-用户年度累计收入统计 DO
 * 用于优化个税计算性能，提前统计好每个人每年的累计易得收入
 *
 * @author QQ
 */
@TableName("backend_user_annual_income")
@KeySequence("backend_user_annual_income_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserAnnualIncomeDO extends BaseDO {

    /**
     * 主键
     */
    @TableId
    private Long id;
    /**
     * 用户ID (关联 backend_user_info.id)
     */
    private Long userId;
    /**
     * 统计年份 (如: 2024)
     */
    private Integer year;
    /**
     * 累计应纳税所得额（累计税前佣金金额）
     */
    private BigDecimal cumulativeAmount;
    /**
     * 租户编号
     */
    private Long tenantId;

}
