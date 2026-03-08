package cn.c2p.mes.module.infra.controller.admin.db.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 数据源配置创建/修改 Request VO")
@Data
public class DataSourceConfigSaveReqVO {

    @Schema(description = "主键编号", example = "1024")
    private Long id;

    @Schema(description = "数据源名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "test")
    @NotNull(message = "数据源名称不能为空")
    private String name;

    @Schema(description = "数据源类型: 1-数据库连接 2-API接口 3-文件导入 4-FTP/SFTP 5-Kafka 6-消息队列", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "数据源类型不能为空")
    private Integer type;

    @Schema(description = "数据源连接（数据库类型必填，其他类型可选）", example = "jdbc:mysql://127.0.0.1:3306/ruoyi-vue-pro")
    private String url;

    @Schema(description = "用户名（数据库类型必填，其他类型可选）", example = "root")
    private String username;

    @Schema(description = "密码（数据库类型必填，其他类型可选）", example = "123456")
    private String password;

    @Schema(description = "数据源配置信息(JSON格式)", example = "{\"baseUrl\":\"https://api.example.com\",\"method\":\"GET\"}")
    private String config;

}
