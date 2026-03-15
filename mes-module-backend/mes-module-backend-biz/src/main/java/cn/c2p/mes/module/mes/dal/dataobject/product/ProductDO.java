package cn.c2p.mes.module.mes.dal.dataobject.product;

import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 产品定义 DO
 *
 * @author QQ
 */
@TableName("mes_product")
@KeySequence("mes_product_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 产品编号（创建后不可修改）
     */
    private String code;
    /**
     * 产品名称
     */
    private String name;
    /**
     * 规格型号
     */
    private String spec;
    /**
     * 计量单位ID，关联 mes_unit.id
     */
    private Long unitId;
    /**
     * 默认工艺路线ID，关联 mes_route.id
     */
    private Long defaultRouteId;
    /**
     * 当前库存数量（由入库/出库自动维护）
     */
    private BigDecimal stockQty;
    /**
     * 库存预警数量，低于该值时报警
     */
    private BigDecimal stockWarnQty;
    /**
     * 自定义字段 JSON Map<String,Object>
     */
    private String customFields;
    /**
     * 备注
     */
    private String remark;

}