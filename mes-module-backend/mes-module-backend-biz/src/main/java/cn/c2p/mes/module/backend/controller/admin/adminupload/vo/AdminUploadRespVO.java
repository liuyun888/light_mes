package cn.c2p.mes.module.backend.controller.admin.adminupload.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 文件上传 Response VO")
@Data
@ExcelIgnoreUnannotated
public class AdminUploadRespVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "13239")
    @ExcelProperty("主键")
    private Integer id;

    @Schema(description = "aid", example = "29469")
    @ExcelProperty("aid")
    private Integer aid;

    @Schema(description = "uid", example = "30487")
    @ExcelProperty("uid")
    private Integer uid;

    @Schema(description = "名称", example = "李四")
    @ExcelProperty("名称")
    private String name;

    @Schema(description = "目录")
    @ExcelProperty("目录")
    private String dir;

    @Schema(description = "url", example = "https://www.iocoder.cn")
    @ExcelProperty("url")
    private String url;

    @Schema(description = "类型", example = "1")
    @ExcelProperty("类型")
    private String type;

    @Schema(description = "大小")
    @ExcelProperty("大小")
    private String size;

    @Schema(description = "bsize")
    @ExcelProperty("bsize")
    private Integer bsize;

    @Schema(description = "宽")
    @ExcelProperty("宽")
    private Integer width;

    @Schema(description = "高")
    @ExcelProperty("高")
    private Integer height;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private Integer createtime;

    @Schema(description = "平台")
    @ExcelProperty("平台")
    private String platform;

    @Schema(description = "是否删除")
    @ExcelProperty("是否删除")
    private Boolean isdel;

    @Schema(description = "gid", example = "19375")
    @ExcelProperty("gid")
    private Integer gid;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}