package cn.c2p.mes.module.mes.dal.dataobject.norule;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 编号规则配置 DO
 *
 * @author QQ
 */
@TableName("mes_no_rule")
@KeySequence("mes_no_rule_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NoRuleDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 业务类型：work_order / inbound / outbound / product等
     */
    private String bizType;
    /**
     * 编号前缀，如 WO / IN / OUT
     */
    private String prefix;
    /**
     * 是否包含日期：0否 1是
     */
    private Boolean hasDate;
    /**
     * 日期格式，如 yyyyMMdd / yyyyMM
     */
    private String dateFormat;
    /**
     * 流水号长度（4位=0001-9999）
     */
    private Integer seqLength;
    /**
     * 流水号重置周期：daily（每日）/ monthly（每月）/ never（永不）
     */
    private String seqReset;
    /**
     * 预览示例（展示用，系统自动计算填充）
     */
    private String preview;

}