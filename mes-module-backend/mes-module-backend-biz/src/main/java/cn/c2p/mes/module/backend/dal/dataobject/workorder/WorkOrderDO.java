package cn.c2p.mes.module.backend.dal.dataobject.workorder;

import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 轻MES-任务订单 DO
 *
 * @author QQ
 */
@TableName("backend_work_order")
@KeySequence("backend_work_order_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkOrderDO extends BaseDO {

    /**
     * 订单ID
     */
    @TableId
    private Long id;
    /**
     * 任务ID (关联 backend_work_task.id)
     */
    private Long taskId;
    /**
     * 用户ID (关联 backend_user_info.id)
     */
    private Long userId;
    /**
     * 所属企业ID (冗余字段，方便查询)
     */
    private Long deptId;
    /**
     * 状态: 0-待签约, 1-待执行, 2-待审核, 3-待结算, 4-已完成, 5-已驳回, 6-已取消
     */
    private Integer status;
    /**
     * 用户提交的工作成果(如文本描述、图片URL)
     */
    private String submitContent;
    /**
     * 审核/驳回原因
     */
    private String auditReason;
    /**
     * 订单金额快照(元)
     */
    private BigDecimal amount;
    /**
     * 领取时间
     */
    private LocalDateTime receiveTime;
    /**
     * 提交时间
     */
    private LocalDateTime submitTime;
    /**
     * 完成/审核通过时间
     */
    private LocalDateTime finishTime;

}