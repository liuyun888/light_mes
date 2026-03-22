package cn.c2p.mes.module.mes.controller.app.stock.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "用户 App - 入库提交")
@Data
public class AppStockInboundReqVO {

    @NotNull
    @Schema(description = "入库类型：1生产入库 2采购入库 3其他入库")
    private Integer type;

    private LocalDateTime inTime;

    @NotEmpty
    @Valid
    private List<Line> items;

    private String remark;

    @Data
    public static class Line {
        @NotNull
        private Long productId;
        @NotNull
        private BigDecimal qty;
        private String remark;
    }
}
