package cn.c2p.mes.module.mes.controller.admin.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 车间大屏数据（轮询用，与文档 8.3 对齐的简化版）
 */
@Schema(description = "车间看板数据")
@Data
public class BoardDataRespVO {

    @Schema(description = "看板标题")
    private String title = "车间生产看板";

    private BigDecimal todayGoodQty;
    private BigDecimal todayDefectQty;
    private BigDecimal currentShiftQty;

    private List<WorkOrderProgressVO> processingOrders;
    private List<RealtimeBroadcastVO> recentRecords;

}
