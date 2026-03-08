package cn.c2p.mes.module.backend.controller.admin.adminupload.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 文件上传分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class AdminUploadPageReqVO extends PageParam {

    @Schema(description = "aid", example = "29469")
    private Integer aid;

    @Schema(description = "uid", example = "30487")
    private Integer uid;

    @Schema(description = "名称", example = "李四")
    private String name;

    @Schema(description = "目录")
    private String dir;

    @Schema(description = "url", example = "https://www.iocoder.cn")
    private String url;

    @Schema(description = "类型", example = "1")
    private String type;

    @Schema(description = "大小")
    private String size;

    @Schema(description = "bsize")
    private Integer bsize;

    @Schema(description = "宽")
    private Integer width;

    @Schema(description = "高")
    private Integer height;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private Integer[] createtime;

    @Schema(description = "平台")
    private String platform;

    @Schema(description = "是否删除")
    private Boolean isdel;

    @Schema(description = "gid", example = "19375")
    private Integer gid;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime createTime;

    @Schema(description = "关键词")
    private String keywords;

    @Schema(description = "排序 1时间顺序 2时间倒序 3名称顺序 4名称倒序 默认时间倒序")
    private Integer sortOrder;

}