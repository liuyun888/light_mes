package cn.c2p.mes.module.infra.controller.admin.db.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 数据源监控 Response VO")
@Data
public class DataSourceMonitorRespVO {

    @Schema(description = "数据源ID", example = "1")
    private Long id;

    @Schema(description = "数据源名称", example = "master")
    private String name;

    @Schema(description = "数据源连接", example = "jdbc:mysql://127.0.0.1:3306/mes_db")
    private String url;

    @Schema(description = "连接状态: true-正常 false-异常", example = "true")
    private Boolean connectionStatus;

    @Schema(description = "响应时间(毫秒)", example = "50")
    private Long responseTime;

    @Schema(description = "最后检查时间")
    private LocalDateTime lastCheckTime;

    @Schema(description = "错误信息", example = "连接超时")
    private String errorMessage;

    @Schema(description = "数据库类型", example = "MySQL")
    private String dbType;

    @Schema(description = "数据库版本", example = "8.0.33")
    private String dbVersion;

}
