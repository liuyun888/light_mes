package cn.c2p.mes.module.mes.dal.dataobject.device;

import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@TableName("mes_device_output_log")
@KeySequence("mes_device_output_log_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MesDeviceOutputLogDO extends BaseDO {

    @TableId
    private Long id;
    private Long shiftConfigId;
    private Long deviceId;
    private LocalDate workDate;
    private Long procedureId;
    private String procedureName;
    private Long workOrderId;
    private Long taskId;
    private LocalDateTime collectTime;
    private Long counterRaw;
    private BigDecimal incrementQty;
    private Boolean collectSuccess;
    private String errorMsg;
}
