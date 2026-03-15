package cn.c2p.mes.module.mes.dal.dataobject.filterscheme;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 筛选方案（APP端数据可见范围控制） DO
 *
 * @author QQ
 */
@TableName("mes_filter_scheme")
@KeySequence("mes_filter_scheme_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FilterSchemeDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 方案名称
     */
    private String name;
    /**
     * 业务类型：1工单 2任务 3报工
     */
    private Integer bizType;
    /**
     * 使用范围：1全部人 2指定生产人员
     */
    private Integer scopeType;
    /**
     * 指定人员ID列表 JSON Array<Long>（scope_type=2时填写）
     */
    private String scopeUserIds;
    /**
     * 筛选条件 JSON Array<{field,op,value}>
     */
    private String conditions;

}