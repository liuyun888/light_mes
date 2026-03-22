package cn.c2p.mes.module.mes.dal.dataobject.device;

import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

@TableName("mes_device")
@KeySequence("mes_device_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MesDeviceDO extends BaseDO {

    @TableId
    private Long id;
    private String name;
    private String code;
    private Integer deviceType;
    private String protocolType;
    private String ipAddress;
    private Integer port;
    private Integer slaveId;
    private String extraParams;
    private String hslBridgeUrl;
    private Integer connectTimeout;
    private Integer readInterval;
    private Long procedureId;
    private String workshop;
    private Integer status;
    private Integer onlineStatus;
    private LocalDateTime lastOnlineTime;
    private String remark;
}
