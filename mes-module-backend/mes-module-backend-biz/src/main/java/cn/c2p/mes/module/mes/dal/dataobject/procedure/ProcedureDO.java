package cn.c2p.mes.module.mes.dal.dataobject.procedure;

import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 工序定义 DO
 *
 * @author QQ
 */
@TableName("mes_procedure")
@KeySequence("mes_procedure_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcedureDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 工序名称
     */
    private String name;
    /**
     * 计价方式：1计件 2计时 3混合
     */
    private Integer pricingType;
    /**
     * 报工数配比，默认1.00，如0.5表示报工2个等于良品1个
     */
    private BigDecimal reportRatio;
    /**
     * 报工权限用户ID列表 JSON Array<Long>
     */
    private String allowedUsers;
    /**
     * 关联不良品项ID列表 JSON Array<Long>
     */
    private String defectItemIds;
    /**
     * 采集数据字段配置 JSON Array<CollectFieldVO>
     */
    private String collectFields;
    /**
     * 作业指导书，HTML富文本内容
     */
    private String guideContent;
    /**
     * 作业指导图片URL列表 JSON Array<String>
     */
    private String guideImages;
    /**
     * 备注
     */
    private String remark;

}