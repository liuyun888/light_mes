package cn.c2p.mes.module.mes.dal.dataobject.inboundorder;

import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 入库单 DO
 *
 * @author QQ
 */
@TableName("mes_inbound_order")
@KeySequence("mes_inbound_order_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InboundOrderDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 入库单编号（租户内唯一）
     */
    private String inboundNo;
    /**
     * 入库类型：1生产入库 2采购入库 3其他入库
     */
    private Integer inboundType;
    /**
     * 关联工单ID（生产入库时填写）
     */
    private Long workOrderId;
    /**
     * 关联工单编号（冗余快照）
     */
    private String workOrderNo;
    /**
     * 状态：0待审核 1已审核 2已驳回
     */
    private Integer status;
    /**
     * 入库总数量
     */
    private BigDecimal totalQty;
    /**
     * 审核人用户ID
     */
    private Long approveUserId;
    /**
     * 审核时间
     */
    private LocalDateTime approveTime;
    /**
     * 审核备注
     */
    private String approveRemark;
    /**
     * 入库备注
     */
    private String remark;

}