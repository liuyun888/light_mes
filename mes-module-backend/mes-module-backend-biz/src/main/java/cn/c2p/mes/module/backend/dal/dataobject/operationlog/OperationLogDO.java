package cn.c2p.mes.module.backend.dal.dataobject.operationlog;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 轻MES-业务操作日志 DO
 *
 * @author QQ
 */
@TableName("backend_operation_log")
@KeySequence("backend_operation_log_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OperationLogDO extends BaseDO {

    /**
     * 日志ID
     */
    @TableId
    private Long id;
    /**
     * 操作人ID (关联 backend_user_info.id 或 system_user.id)
     */
    private Long userId;
    /**
     * 用户类型: 1-C端工人, 2-B端管理员
     */
    private Integer userType;
    /**
     * 模块名称 (如: 任务模块, 订单模块)
     */
    private String module;
    /**
     * 操作类型 (如: 领取, 提交, 审核)
     */
    private String operateType;
    /**
     * 操作详细内容/备注
     */
    private String content;
    /**
     * 操作IP
     */
    private String ip;

}