package cn.c2p.mes.module.mes.dal.dataobject.customformconfig;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 自定义表单配置（功能开关） DO
 *
 * @author QQ
 */
@TableName("mes_custom_form_config")
@KeySequence("mes_custom_form_config_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomFormConfigDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 表单类型：1销售订单 2生产计划 3装配工单
     */
    private Integer formType;
    /**
     * 状态：0停用 1启用
     */
    private Integer status;

}