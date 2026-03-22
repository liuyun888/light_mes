package cn.c2p.mes.module.mes.controller.admin.record.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "不良品明细")
@Data
public class DefectDetailVO {

    @Schema(description = "不良品项ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "不良品项ID不能为空")
    private Long itemId;

    @Schema(description = "名称快照（服务端填充）")
    private String itemName;

    @Schema(description = "数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "不良数量不能为空")
    private BigDecimal qty;
}
