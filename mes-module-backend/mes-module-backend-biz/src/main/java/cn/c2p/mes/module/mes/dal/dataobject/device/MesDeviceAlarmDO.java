package cn.c2p.mes.module.mes.dal.dataobject.device;

import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

@TableName("mes_device_alarm")
@KeySequence("mes_device_alarm_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MesDeviceAlarmDO extends BaseDO {

    @TableId
    private Long id;
    private Long deviceId;
    private String deviceName;
    private Long pointId;
    private String pointName;
    private Integer alarmType;
    private String alarmValue;
    private String thresholdValue;
    private LocalDateTime alarmTime;
    private LocalDateTime recoverTime;
    private Integer alarmStatus;
    private Long confirmUserId;
    private LocalDateTime confirmTime;
    private String confirmRemark;
}
