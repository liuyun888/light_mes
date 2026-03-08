package cn.c2p.mes.module.infra.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 数据源类型枚举
 *
 * @author system
 */
@Getter
@AllArgsConstructor
public enum DataSourceTypeEnum {

    DATABASE(1, "database", "数据库连接", "支持MySQL、PostgreSQL、Oracle等数据库连接"),
    API(2, "api", "API接口", "通过HTTP/HTTPS接口获取数据"),
    FILE(3, "file", "文件导入", "支持Excel、CSV等文件格式导入"),
    FTP(4, "ftp", "FTP/SFTP", "通过FTP或SFTP协议获取文件"),
    KAFKA(5, "kafka", "Kafka消息队列", "从Kafka消息队列消费数据"),
    MQ(6, "mq", "消息队列", "从RabbitMQ、RocketMQ等消息队列获取数据");

    /**
     * 类型编码
     */
    private final Integer code;

    /**
     * 类型标识
     */
    private final String type;

    /**
     * 类型名称
     */
    private final String name;

    /**
     * 类型描述
     */
    private final String description;

    /**
     * 根据code获取枚举
     */
    public static DataSourceTypeEnum valueOf(Integer code) {
        for (DataSourceTypeEnum typeEnum : values()) {
            if (typeEnum.getCode().equals(code)) {
                return typeEnum;
            }
        }
        return null;
    }

    /**
     * 根据type获取枚举
     */
    public static DataSourceTypeEnum getByType(String type) {
        for (DataSourceTypeEnum typeEnum : values()) {
            if (typeEnum.getType().equals(type)) {
                return typeEnum;
            }
        }
        return null;
    }

}
