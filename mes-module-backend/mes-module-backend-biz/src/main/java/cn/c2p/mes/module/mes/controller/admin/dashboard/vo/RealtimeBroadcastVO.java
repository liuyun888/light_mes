package cn.c2p.mes.module.mes.controller.admin.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "生产实时播报")
@Data
public class RealtimeBroadcastVO {

    private String userName;
    private String procedureName;
    private BigDecimal goodQty;
    private BigDecimal defectQty;
    private LocalDateTime createTime;
    private String orderNo;
    private String productName;

    @Schema(description = "格式化文案")
    private String displayText;

}
