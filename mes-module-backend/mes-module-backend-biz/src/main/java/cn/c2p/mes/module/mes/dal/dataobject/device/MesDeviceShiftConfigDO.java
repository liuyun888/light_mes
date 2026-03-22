package cn.c2p.mes.module.mes.dal.dataobject.device;

import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@TableName("mes_device_shift_config")
@KeySequence("mes_device_shift_config_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MesDeviceShiftConfigDO extends BaseDO {

    @TableId
    private Long id;
    private Long deviceId;
    private String deviceName;
    private LocalDate workDate;
    private Integer shiftType;
    private LocalDateTime shiftStartTime;
    private LocalDateTime shiftEndTime;
    private Long workOrderId;
    private String workOrderNo;
    private Long taskId;
    private Long procedureId;
    private String procedureName;
    private Long productId;
    private String productName;
    private Long outputPointId;
    private String outputPointCode;
    private Integer counterMode;
    private Long baselineValue;
    private Long lastCounterValue;
    private BigDecimal planQty;
    private BigDecimal actualQty;
    private Integer status;
    private String endReason;
    private String remark;
}
