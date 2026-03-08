package cn.c2p.mes.module.system.dal.dataobject.rolepageconfig;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 角色页面配置 DO
 *
 * @author QQ
 */
@TableName("system_role_page_config")
@KeySequence("system_role_page_config_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RolePageConfigDO extends BaseDO {

    /**
     * 配置ID
     */
    @TableId
    private Long id;
    /**
     * 角色ID
     */
    private Long roleId;
    /**
     * 页面路由
     */
    private String pageRoute;
    /**
     * 列表展示字段集(JSON格式存储字段名数组)
     */
    private String displayColumns;
    /**
     * 搜索条件字段集(JSON格式存储字段名数组)
     */
    private String searchColumns;

}