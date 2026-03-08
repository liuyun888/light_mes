package cn.c2p.mes.module.infra.dal.dataobject.config;

import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 参数配置变更审计日志表
 *
 * @author lyk
 */
@TableName("infra_config_audit_log")
@KeySequence("infra_config_audit_log_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ConfigAuditLogDO extends BaseDO {

    /**
     * 日志主键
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
     * 操作类型：CREATE, UPDATE, DELETE, ROLLBACK
     */
    private String operationType;

    /**
     * 操作前值
     */
    private String oldValue;

    /**
     * 操作后值
     */
    private String newValue;

    /**
     * 操作人ID
     */
    private Long operatorId;

    /**
     * 操作人名称
     */
    private String operatorName;

    /**
     * 操作IP
     */
    private String operatorIp;

    /**
     * 操作描述
     */
    private String description;

    /**
     * 版本号（如果是回滚操作）
     */
    private String version;

}
