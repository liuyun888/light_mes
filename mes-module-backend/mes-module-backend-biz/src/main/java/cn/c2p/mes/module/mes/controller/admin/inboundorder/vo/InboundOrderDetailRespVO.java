package cn.c2p.mes.module.mes.controller.admin.inboundorder.vo;

import cn.c2p.mes.module.mes.controller.admin.inbounditem.vo.InboundItemRespVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Schema(description = "管理后台 - 入库单详情（含明细）")
@Data
@EqualsAndHashCode(callSuper = true)
public class InboundOrderDetailRespVO extends InboundOrderRespVO {

    @Schema(description = "明细行")
    private List<InboundItemRespVO> items;

}
