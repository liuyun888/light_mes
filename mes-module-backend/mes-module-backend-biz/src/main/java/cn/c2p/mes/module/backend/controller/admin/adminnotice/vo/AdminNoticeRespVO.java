package cn.c2p.mes.module.backend.controller.admin.adminnotice.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 消息通知 Response VO")
@Data
@ExcelIgnoreUnannotated
public class AdminNoticeRespVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "27194")
    @ExcelProperty("主键")
    private Integer id;

    @Schema(description = "aid", example = "4505")
    @ExcelProperty("aid")
    private Integer aid;

    @Schema(description = "bid", example = "3041")
    @ExcelProperty("bid")
    private Integer bid;

    @Schema(description = "uid", example = "31620")
    @ExcelProperty("uid")
    private Integer uid;

    @Schema(description = "标题")
    @ExcelProperty("标题")
    private String title;

    @Schema(description = "内容")
    @ExcelProperty("内容")
    private String content;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private Integer createtime;

    @Schema(description = "是否已读")
    @ExcelProperty("是否已读")
    private Boolean isread;

    @Schema(description = "读取时间")
    @ExcelProperty("读取时间")
    private Integer readtime;

    @Schema(description = "0系统发送 1总后台发送 2管理员发送", example = "1")
    @ExcelProperty("0系统发送 1总后台发送 2管理员发送")
    private Boolean type;

    @Schema(description = "org_id", example = "24525")
    @ExcelProperty("org_id")
    private Integer orgId;

    @Schema(description = "录入人")
    @ExcelProperty("录入人")
    private Integer createAdmin;

    @Schema(description = "保单号")
    @ExcelProperty("保单号")
    private String policyNo;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}