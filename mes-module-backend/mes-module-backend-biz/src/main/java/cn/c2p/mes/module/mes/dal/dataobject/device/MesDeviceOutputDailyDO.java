package cn.c2p.mes.module.mes.dal.dataobject.device;

import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@TableName("mes_device_output_daily")
@KeySequence("mes_device_output_daily_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MesDeviceOutputDailyDO extends BaseDO {

    @TableId
    private Long id;
    private Long deviceId;
    private String deviceName;
    private String deviceCode;
    private LocalDate workDate;
    private Integer shiftType;
    private Long procedureId;
    private String procedureName;
    private Long workOrderId;
    private String workOrderNo;
    private String productName;
    private BigDecimal planQty;
    private BigDecimal actualQty;
    private String hourlyQty;
    private BigDecimal oeeRate;
    private BigDecimal qualifyRate;
    private LocalDateTime lastAggregatedAt;
}
