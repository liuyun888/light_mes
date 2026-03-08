package cn.c2p.mes.module.infra.dal.dataobject.config;

import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 参数配置版本历史表
 *
 * @author lyk
 */
@TableName("infra_config_version")
@KeySequence("infra_config_version_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ConfigVersionDO extends BaseDO {

    /**
     * 版本主键
     */
    @TableId
    private Long id;

    /**
     * 参数配置ID
     */
    private Long configId;

    /**
     * 参数键名
     */
    private String configKey;

    /**
     * 参数键值
     */
    private String value;

    /**
     * 版本号
     */
    private String version;

    /**
     * 版本描述
     */
    private String description;

    /**
     * 是否当前版本
     */
    private Boolean isCurrent;

    /**
     * 创建人ID
     */
    private Long creatorId;

    /**
     * 创建人名称
     */
    private String creatorName;

}
