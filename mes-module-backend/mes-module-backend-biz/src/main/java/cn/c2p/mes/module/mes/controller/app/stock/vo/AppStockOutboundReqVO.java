package cn.c2p.mes.module.mes.controller.app.stock.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "用户 App - 出库提交")
@Data
public class AppStockOutboundReqVO {

    @NotNull
    @Schema(description = "出库类型：1生产领料 2销售出库 3其他出库")
    private Integer type;

    private LocalDateTime outTime;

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
