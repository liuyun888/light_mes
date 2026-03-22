package cn.c2p.mes.module.mes.dal.dataobject.device;

import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

@TableName("mes_device_collect_log")
@KeySequence("mes_device_collect_log_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MesDeviceCollectLogDO extends BaseDO {

    @TableId
    private Long id;
    private Long deviceId;
    private String deviceName;
    private Long pointId;
    private String pointName;
    private String pointCode;
    private String rawValue;
    private String engValue;
    private String unit;
    private LocalDateTime collectTime;
    private Boolean collectSuccess;
    private String errorMsg;
    private Boolean alarmTriggered;
    private Long recordId;
}
