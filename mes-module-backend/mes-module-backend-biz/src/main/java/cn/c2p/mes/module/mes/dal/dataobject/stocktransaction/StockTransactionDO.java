package cn.c2p.mes.module.mes.dal.dataobject.stocktransaction;

import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import java.math.BigDecimal;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 库存收发明细流水 DO
 *
 * @author QQ
 */
@TableName("mes_stock_transaction")
@KeySequence("mes_stock_transaction_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockTransactionDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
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
     * 业务类型：1入库 2出库
     */
    private Integer bizType;
    /**
     * 关联业务单据ID（入库单/出库单ID）
     */
    private Long bizId;
    /**
     * 关联业务单据编号（快照）
     */
    private String bizNo;
    /**
     * 变动数量（正数入库，负数出库）
     */
    private BigDecimal qty;
    /**
     * 变动前库存数量
     */
    private BigDecimal beforeQty;
    /**
     * 变动后库存数量
     */
    private BigDecimal afterQty;
    /**
     * 备注
     */
    private String remark;

}