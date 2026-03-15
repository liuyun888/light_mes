package cn.c2p.mes.module.mes.dal.dataobject.columnconfig;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 列配置（用户级别） DO
 *
 * @author QQ
 */
@TableName("mes_column_config")
@KeySequence("mes_column_config_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ColumnConfigDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 用户ID
     */
    private Long userId;
    /**
     * 页面编码，如：work_order_list / task_list
     */
    private String pageCode;
    /**
     * 列配置 JSON Array，格式：[{field,label,visible,sort}]
     */
    private String config;

}