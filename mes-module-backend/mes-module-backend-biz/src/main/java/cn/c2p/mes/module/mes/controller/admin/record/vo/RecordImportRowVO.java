package cn.c2p.mes.module.mes.controller.admin.record.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "报工导入单行")
@Data
public class RecordImportRowVO {

    @NotBlank(message = "工单编号不能为空")
    private String orderNo;

    @NotBlank(message = "工序名称不能为空")
    private String procedureName;

    @NotBlank(message = "报工人账号不能为空")
    private String username;

    private BigDecimal goodQty;
    private BigDecimal defectQty;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String remark;
}
