package cn.c2p.mes.module.mes.dal.dataobject.statistics;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class RealtimeBroadcastRow {

    private String userName;
    private String procedureName;
    private BigDecimal goodQty;
    private BigDecimal defectQty;
    private LocalDateTime createTime;
    private String orderNo;
    private String productName;

}
