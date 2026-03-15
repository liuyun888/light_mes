package cn.c2p.mes.module.mes.dal.dataobject.task;

import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import java.math.BigDecimal;
import java.math.BigDecimal;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 工序任务（工单下每道工序对应一条记录） DO
 *
 * @author QQ
 */
@TableName("mes_task")
@KeySequence("mes_task_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 工单ID，关联 mes_work_order.id
     */
    private Long workOrderId;
    /**
     * 工序ID，关联 mes_procedure.id
     */
    private Long procedureId;
    /**
     * 工序名称（快照，创建时固化）
     */
    private String procedureName;
    /**
     * 工序顺序，从1开始
     */
    private Integer seq;
    /**
     * 任务状态：0未开始 1执行中 2已结束
     */
    private Integer status;
    /**
     * 计价方式（冗余自工序）：1计件 2计时 3混合
     */
    private Integer pricingType;
    /**
     * 计划数量（继承自工艺路线或工单）
     */
    private BigDecimal planQty;
    /**
     * 累计良品数（报工汇总）
     */
    private BigDecimal goodQty;
    /**
     * 累计不良品数（报工汇总）
     */
    private BigDecimal defectQty;
    /**
     * 报工数配比（继承自工序）
     */
    private BigDecimal reportRatio;
    /**
     * 分配人员ID列表 JSON Array<Long>
     */
    private String assigneeIds;
    /**
     * 计划开始时间
     */
    private LocalDateTime planStart;
    /**
     * 计划结束时间
     */
    private LocalDateTime planEnd;

}