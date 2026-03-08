package cn.c2p.mes.module.backend.controller.admin.adminupload.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 文件上传新增/修改 Request VO")
@Data
public class AdminUploadSaveReqVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "13239")
    private Integer id;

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
    private Integer createtime;

    @Schema(description = "平台")
    private String platform;

    @Schema(description = "是否删除")
    private Boolean isdel;

    @Schema(description = "分组ID 空代表未分组", example = "19375")
    private Integer gid;

}