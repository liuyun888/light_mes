package cn.c2p.mes.module.mes.dal.dataobject.operationlog;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 操作日志（工单/任务/报工/库存变更记录） DO
 *
 * @author QQ
 */
@TableName("mes_operation_log")
@KeySequence("mes_operation_log_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OperationLogDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 业务类型：1工单 2任务 3报工 4入库 5出库
     */
    private Integer bizType;
    /**
     * 业务对象ID
     */
    private Long bizId;
    /**
     * 业务对象编号（快照，如工单编号）
     */
    private String bizNo;
    /**
     * 操作类型：CREATE/UPDATE/DELETE/START/FINISH/CANCEL/APPROVE/REJECT等
     */
    private String opType;
    /**
     * 操作人用户ID
     */
    private Long opUserId;
    /**
     * 操作人姓名（快照）
     */
    private String opUserName;
    /**
     * 操作时间
     */
    private LocalDateTime opTime;
    /**
     * 操作内容描述（变更前后对比JSON）
     */
    private String opContent;

}