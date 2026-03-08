package cn.c2p.mes.module.backend.dal.dataobject.displaycolumns;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 用户显示列设置 DO
 *
 * @author ZYQ
 */
@TableName("backend_display_columns")
@KeySequence("backend_display_columns_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DisplayColumnsDO extends BaseDO {

    /**
     * ID
     */
    @TableId
    private Long id;
    /**
     * 页面api
     */
    private String apiKey;
    /**
     * 页面名称
     */
    private String apiName;
    /**
     * json串
     */
    private String content;

}