package cn.c2p.mes.module.mes.dal.dataobject.customform;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 自定义表单单据（批量工单来源） DO
 *
 * @author QQ
 */
@TableName("mes_custom_form")
@KeySequence("mes_custom_form_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomFormDO extends BaseDO {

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
     * 单据编号（租户内唯一）
     */
    private String formNo;
    /**
     * 状态：0草稿 1已提交
     */
    private Integer status;
    /**
     * 备注
     */
    private String remark;

}