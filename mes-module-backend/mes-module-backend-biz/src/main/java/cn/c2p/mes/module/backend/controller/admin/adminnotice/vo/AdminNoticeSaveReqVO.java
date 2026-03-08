package cn.c2p.mes.module.backend.controller.admin.adminnotice.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 消息通知新增/修改 Request VO")
@Data
public class AdminNoticeSaveReqVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "27194")
    private Integer id;

    @Schema(description = "aid", example = "4505")
    private Integer aid;

    @Schema(description = "bid", example = "3041")
    private Integer bid;

    @Schema(description = "uid", example = "31620")
    private Integer uid;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "创建时间")
    private Integer createtime;

    @Schema(description = "是否已读")
    private Boolean isread;

    @Schema(description = "读取时间")
    private Integer readtime;

    @Schema(description = "0系统发送 1总后台发送 2管理员发送", example = "1")
    private Boolean type;

    @Schema(description = "org_id", example = "24525")
    private Integer orgId;

    @Schema(description = "录入人")
    private Integer createAdmin;

    @Schema(description = "保单号")
    private String policyNo;

}