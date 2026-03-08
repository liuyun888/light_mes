package cn.c2p.mes.module.backend.dal.dataobject.worktask;

import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 轻MES-任务 DO
 *
 * @author QQ
 */
@TableName("backend_work_task")
@KeySequence("backend_work_task_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkTaskDO extends BaseDO {

    /**
     * 任务ID
     */
    @TableId
    private Long id;
    /**
     * 发布企业ID (关联 system_dept.id)
     */
    private Long deptId;
    /**
     * 任务标题
     */
    private String title;
    /**
     * 任务详情/描述
     */
    private String content;
    /**
     * 单价(元)
     */
    private BigDecimal price;
    /**
     * 总数量(人次)
     */
    private Integer totalNum;
    /**
     * 状态: 0-草稿, 1-已发布, 2-已结束, 3-已关闭
     */
    private Integer status;
    /**
     * 截止时间
     */
    private LocalDateTime deadlineTime;
    /**
     * 法大大合同模板ID
     */
    private String contractTemplateId;

}