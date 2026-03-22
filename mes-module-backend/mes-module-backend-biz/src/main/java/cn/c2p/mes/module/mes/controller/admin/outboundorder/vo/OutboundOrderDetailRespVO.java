package cn.c2p.mes.module.mes.controller.admin.outboundorder.vo;

import cn.c2p.mes.module.mes.controller.admin.outbounditem.vo.OutboundItemRespVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Schema(description = "管理后台 - 出库单详情（含明细）")
@Data
@EqualsAndHashCode(callSuper = true)
public class OutboundOrderDetailRespVO extends OutboundOrderRespVO {

    @Schema(description = "明细行")
    private List<OutboundItemRespVO> items;

}
