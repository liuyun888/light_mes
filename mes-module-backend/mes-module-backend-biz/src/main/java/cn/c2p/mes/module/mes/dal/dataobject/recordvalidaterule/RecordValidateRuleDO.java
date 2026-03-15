package cn.c2p.mes.module.mes.dal.dataobject.recordvalidaterule;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 报工表单提交校验规则 DO
 *
 * @author QQ
 */
@TableName("mes_record_validate_rule")
@KeySequence("mes_record_validate_rule_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecordValidateRuleDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 规则名称
     */
    private String name;
    /**
     * 状态：0停用 1启用
     */
    private Integer status;
    /**
     * 校验表达式（支持变量：${good_qty}/${defect_qty}/${plan_qty}等）
     */
    private String ruleExpr;
    /**
     * 校验不通过时的错误提示
     */
    private String errorMsg;
    /**
     * 排序（数字小优先执行）
     */
    private Integer sort;

}