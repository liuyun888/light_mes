package cn.c2p.mes.module.mes.dal.dataobject.defectitem;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 不良品项 DO
 *
 * @author QQ
 */
@TableName("mes_defect_item")
@KeySequence("mes_defect_item_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DefectItemDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 不良品项名称，如：划伤、变形、尺寸超差
     */
    private String name;
    /**
     * 备注
     */
    private String remark;

}