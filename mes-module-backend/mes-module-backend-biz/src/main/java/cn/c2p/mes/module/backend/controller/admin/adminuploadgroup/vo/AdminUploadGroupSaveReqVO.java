package cn.c2p.mes.module.backend.controller.admin.adminuploadgroup.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 文件上传分组新增/修改 Request VO")
@Data
public class AdminUploadGroupSaveReqVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "9232")
    private Integer id;

    @Schema(description = "aid", example = "14787")
    private Integer aid;

    @Schema(description = "uid", example = "6988")
    private Integer uid;

    @Schema(description = "名称", example = "张三")
    private String name;

    @Schema(description = "创建时间")
    private Integer createtime;

    @Schema(description = "排序")
    private Integer sort;

}