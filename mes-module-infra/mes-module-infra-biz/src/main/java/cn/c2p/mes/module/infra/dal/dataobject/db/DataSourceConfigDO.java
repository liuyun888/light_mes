package cn.c2p.mes.module.infra.dal.dataobject.db;

import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;
import cn.c2p.mes.framework.mybatis.core.type.EncryptTypeHandler;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 数据源配置
 *
 * @author lyk
 */
@TableName(value = "infra_data_source_config", autoResultMap = true)
@KeySequence("infra_data_source_config_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
public class DataSourceConfigDO extends BaseDO {

    /**
     * 主键编号 - Master 数据源
     */
    public static final Long ID_MASTER = 0L;

    /**
     * 主键编号
     */
    private Long id;
    
    /**
     * 连接名
     */
    private String name;

    /**
     * 数据源类型: 1-数据库连接 2-API接口 3-文件导入 4-FTP/SFTP 5-Kafka 6-消息队列
     */
    private Integer type;

    /**
     * 数据源连接（数据库类型必填，其他类型可选）
     */
    private String url;
    
    /**
     * 用户名（数据库类型必填，其他类型可选）
     */
    private String username;
    
    /**
     * 密码（数据库类型必填，其他类型可选）
     */
    @TableField(typeHandler = EncryptTypeHandler.class)
    private String password;

    /**
     * 数据源配置信息(JSON格式)
     * 不同类型数据源的特定配置：
     * - API类型: {"baseUrl": "https://api.example.com", "method": "GET", "headers": {}, "authType": "bearer", "timeout": 5000}
     * - 文件类型: {"fileType": "excel", "path": "/path/to/file", "encoding": "UTF-8"}
     * - FTP类型: {"host": "ftp.example.com", "port": 21, "path": "/data", "passiveMode": true}
     * - Kafka类型: {"bootstrapServers": "localhost:9092", "topic": "data-topic", "groupId": "consumer-group"}
     */
    private String config;

}
