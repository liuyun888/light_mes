package cn.c2p.mes.module.mes.dal.dataobject.customformitem;

import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 自定义表单明细（每行对应一个工单） DO
 *
 * @author QQ
 */
@TableName("mes_custom_form_item")
@KeySequence("mes_custom_form_item_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomFormItemDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 表单单据ID，关联 mes_custom_form.id
     */
    private Long formId;
    /**
     * 产品ID
     */
    private Long productId;
    /**
     * 产品名称（快照）
     */
    private String productName;
    /**
     * 计划数量
     */
    private BigDecimal planQty;
    /**
     * 生成的工单ID，关联 mes_work_order.id
     */
    private Long workOrderId;
    /**
     * 工单自定义字段 JSON Map<String,Object>
     */
    private String customFields;

}