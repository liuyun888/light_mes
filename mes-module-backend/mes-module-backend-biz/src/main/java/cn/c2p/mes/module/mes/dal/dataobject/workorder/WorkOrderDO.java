package cn.c2p.mes.module.mes.dal.dataobject.workorder;

import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import java.math.BigDecimal;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 生产工单 DO
 *
 * @author QQ
 */
@TableName("mes_work_order")
@KeySequence("mes_work_order_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkOrderDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 工单编号（租户内唯一）
     */
    private String orderNo;
    /**
     * 产品ID
     */
    private Long productId;
    /**
     * 产品名称（快照，创建时固化）
     */
    private String productName;
    /**
     * 产品编号（快照，创建时固化）
     */
    private String productCode;
    /**
     * 工艺路线ID（快照来源，可为空）
     */
    private Long routeId;
    /**
     * 工单状态：0未开始 1执行中 2已结束 3已取消
     */
    private Integer status;
    /**
     * 计划数量
     */
    private BigDecimal planQty;
    /**
     * 累计良品数（报工汇总）
     */
    private BigDecimal goodQty;
    /**
     * 累计不良品数（报工汇总）
     */
    private BigDecimal defectQty;
    /**
     * 计划开始时间
     */
    private LocalDateTime planStart;
    /**
     * 计划结束时间
     */
    private LocalDateTime planEnd;
    /**
     * 实际开始时间（点击"开始"时自动填充）
     */
    private LocalDateTime actualStart;
    /**
     * 实际结束时间（点击"结束"时自动填充）
     */
    private LocalDateTime actualEnd;
    /**
     * 工单二维码图片OSS URL（异步生成）
     */
    private String qrCodeUrl;
    /**
     * 自定义字段 JSON Map<String,Object>
     */
    private String customFields;
    /**
     * 备注
     */
    private String remark;

}