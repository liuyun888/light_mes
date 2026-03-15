package cn.c2p.mes.module.mes.dal.dataobject.routeprocedure;

import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 工艺路线-工序关联（有序） DO
 *
 * @author QQ
 */
@TableName("mes_route_procedure")
@KeySequence("mes_route_procedure_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RouteProcedureDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 工艺路线ID，关联 mes_route.id
     */
    private Long routeId;
    /**
     * 工序ID，关联 mes_procedure.id
     */
    private Long procedureId;
    /**
     * 工序顺序，从1开始
     */
    private Integer seq;
    /**
     * 该工序计划数（覆盖工单默认值，可为空）
     */
    private BigDecimal planQty;
    /**
     * 报工数配比（冗余自工序，可被工单任务覆盖）
     */
    private BigDecimal reportRatio;

}