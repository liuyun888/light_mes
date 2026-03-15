package cn.c2p.mes.module.mes.dal.dataobject.inbounditem;

import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 入库单明细 DO
 *
 * @author QQ
 */
@TableName("mes_inbound_item")
@KeySequence("mes_inbound_item_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InboundItemDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 入库单ID，关联 mes_inbound_order.id
     */
    private Long inboundOrderId;
    /**
     * 产品ID
     */
    private Long productId;
    /**
     * 产品名称（快照）
     */
    private String productName;
    /**
     * 产品编号（快照）
     */
    private String productCode;
    /**
     * 入库数量
     */
    private BigDecimal qty;
    /**
     * 计量单位ID（快照）
     */
    private Long unitId;
    /**
     * 计量单位名称（快照）
     */
    private String unitName;
    /**
     * 明细备注
     */
    private String remark;

}