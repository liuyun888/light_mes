package cn.c2p.mes.module.mes.controller.admin.customform.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 自定义表单单据（批量工单来源）新增/修改 Request VO")
@Data
public class CustomFormSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "23564")
    private Long id;

    @Schema(description = "表单类型：1销售订单 2生产计划 3装配工单", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "表单类型：1销售订单 2生产计划 3装配工单不能为空")
    private Integer formType;

    @Schema(description = "单据编号（租户内唯一）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "单据编号（租户内唯一）不能为空")
    private String formNo;

    @Schema(description = "状态：0草稿 1已提交", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "状态：0草稿 1已提交不能为空")
    private Integer status;

    @Schema(description = "备注", example = "随便")
    private String remark;

}