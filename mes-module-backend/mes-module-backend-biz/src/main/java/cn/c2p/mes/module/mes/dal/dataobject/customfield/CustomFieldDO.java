package cn.c2p.mes.module.mes.dal.dataobject.customfield;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 自定义字段配置（各模块扩展字段定义） DO
 *
 * @author QQ
 */
@TableName("mes_custom_field")
@KeySequence("mes_custom_field_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomFieldDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 业务类型：1产品 2工序 3工单 4报工 5用户
     */
    private Integer bizType;
    /**
     * 字段Key（英文，同租户同bizType下唯一，代码引用用）
     */
    private String fieldKey;
    /**
     * 字段显示名称
     */
    private String fieldName;
    /**
     * 字段类型：1文本 2数字 3时间 4拍照 5单选 6复选 7公式 8关联对象 9关联属性
     */
    private Integer fieldType;
    /**
     * 是否必填：0否 1是
     */
    private Boolean required;
    /**
     * 选项列表（type=5/6时必填）JSON Array<String>
     */
    private String options;
    /**
     * 公式表达式（type=7时填写）
     */
    private String formula;
    /**
     * 关联对象业务类型（type=8时必填）
     */
    private Integer refBizType;
    /**
     * 关联属性字段Key（type=9时必填）
     */
    private String refField;
    /**
     * 显示排序
     */
    private Integer sort;
    /**
     * 备注
     */
    private String remark;

}