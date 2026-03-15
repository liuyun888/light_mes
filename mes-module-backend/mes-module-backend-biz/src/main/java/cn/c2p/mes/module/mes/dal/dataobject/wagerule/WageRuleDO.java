package cn.c2p.mes.module.mes.dal.dataobject.wagerule;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 绩效工资匹配规则 DO
 *
 * @author QQ
 */
@TableName("mes_wage_rule")
@KeySequence("mes_wage_rule_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WageRuleDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 状态：0草稿 1执行中
     */
    private Integer status;
    /**
     * 取数维度 JSON Array<String>，如 ["product","procedure","user"]
     */
    private String dimensions;
    /**
     * 优先级组合 JSON Array<Array<String>>，如 [["product","procedure"],["procedure"]]
     */
    private String priority;
    /**
     * 备注
     */
    private String remark;

}