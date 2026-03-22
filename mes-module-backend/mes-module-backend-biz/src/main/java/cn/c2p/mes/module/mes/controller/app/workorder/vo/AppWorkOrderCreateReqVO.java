package cn.c2p.mes.module.mes.controller.app.workorder.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "用户 App - 创建工单")
@Data
public class AppWorkOrderCreateReqVO {

    @NotEmpty
    private String orderNo;
    @NotNull
    private Long productId;
    @NotNull
    private BigDecimal planQty;
    private Long routeId;
    private List<Long> procedureIds;
    private LocalDateTime planStart;
    private LocalDateTime planEnd;
    private String remark;
}
