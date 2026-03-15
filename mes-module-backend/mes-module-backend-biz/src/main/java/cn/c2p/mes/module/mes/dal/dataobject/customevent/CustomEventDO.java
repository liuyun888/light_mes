package cn.c2p.mes.module.mes.dal.dataobject.customevent;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 自定义事件规则（自动化触发配置） DO
 *
 * @author QQ
 */
@TableName("mes_custom_event")
@KeySequence("mes_custom_event_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomEventDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 事件规则名称
     */
    private String name;
    /**
     * 状态：0停用 1启用
     */
    private Integer status;
    /**
     * 触发表单类型：task / record
     */
    private String triggerForm;
    /**
     * 触发条件 JSON Array，如：[{field,op,value}]
     */
    private String triggerCondition;
    /**
     * 执行表单类型：task / work_order
     */
    private String execForm;
    /**
     * 执行动作：start_task / finish_task / finish_work_order
     */
    private String execAction;
    /**
     * 执行过滤：current_order / next_procedure
     */
    private String execFilter;
    /**
     * 规则排序（数字小优先）
     */
    private Integer sort;

}