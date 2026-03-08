package cn.c2p.mes.module.backend.dal.dataobject.apikey;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * API密钥配置 DO
 *
 * @author QQ
 */
@TableName("backend_api_key_config")
@KeySequence("backend_api_key_config_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiKeyConfigDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 客户标识
     */
    private String clientId;
    /**
     * API密钥
     */
    private String apiKey;
    /**
     * API密钥密文
     */
    private String apiSecret;
    /**
     * 允许的IP白名单
     */
    private String allowedIps;
    /**
     * 状态：1-启用，0-禁用
     */
    private Integer status;
    /**
     * 密钥有效期
     */
    private LocalDateTime expireTime;
    /**
     * 每日调用次数限制
     */
    private Integer dailyLimit;
    /**
     * 今日已调用次数
     */
    private Integer todayCount;
    /**
     * 最后调用时间
     */
    private LocalDateTime lastCallTime;
    /**
     * 权限列表
     */
    private String permissions;
    /**
     * 客户名称
     */
    private String clientName;
    /**
     * 联系人信息
     */
    private String contactInfo;

}