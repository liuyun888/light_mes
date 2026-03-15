package cn.c2p.mes.module.mes.dal.dataobject.record;

import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import java.math.BigDecimal;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 报工记录 DO
 *
 * @author QQ
 */
@TableName("mes_record")
@KeySequence("mes_record_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecordDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 任务ID，关联 mes_task.id
     */
    private Long taskId;
    /**
     * 工单ID（冗余，加速查询）
     */
    private Long workOrderId;
    /**
     * 工序ID（冗余）
     */
    private Long procedureId;
    /**
     * 工序名称（快照）
     */
    private String procedureName;
    /**
     * 报工人用户ID
     */
    private Long userId;
    /**
     * 报工人姓名（快照）
     */
    private String userName;
    /**
     * 计价方式：1计件 2计时 3混合
     */
    private Integer pricingType;
    /**
     * 原始报工数（工人填写，配比换算前）
     */
    private BigDecimal reportQty;
    /**
     * 良品数（= report_qty × report_ratio）
     */
    private BigDecimal goodQty;
    /**
     * 不良品数
     */
    private BigDecimal defectQty;
    /**
     * 不良品明细 JSON Array<{itemId,itemName,qty}>
     */
    private String defectDetail;
    /**
     * 报工开始时间（计时工序必填）
     */
    private LocalDateTime startTime;
    /**
     * 报工结束时间（计时工序必填）
     */
    private LocalDateTime endTime;
    /**
     * 实际工作时长（分钟，由开始/结束时间自动计算）
     */
    private Integer workMinutes;
    /**
     * 计算所得工资（元）
     */
    private BigDecimal wageAmount;
    /**
     * 报工照片OSS URL列表 JSON Array<String>（最多10张）
     */
    private String photos;
    /**
     * 采集数据 JSON Map<String,Object>（工序配置的采集字段值）
     */
    private String collectData;
    /**
     * 自定义字段 JSON Map<String,Object>
     */
    private String customFields;
    /**
     * 审批状态：0待审批 1已通过 2已驳回
     */
    private Integer status;
    /**
     * 审批人用户ID
     */
    private Long approveUserId;
    /**
     * 审批时间
     */
    private LocalDateTime approveTime;
    /**
     * 审批备注（驳回原因）
     */
    private String approveRemark;
    /**
     * 报工备注
     */
    private String remark;

}