package cn.c2p.mes.module.mes.dal.dataobject.device;

import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

@TableName("mes_device_point")
@KeySequence("mes_device_point_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MesDevicePointDO extends BaseDO {

    @TableId
    private Long id;
    private Long deviceId;
    private String pointName;
    private String pointCode;
    private String address;
    private String dataType;
    private Integer stringLength;
    private String unit;
    private BigDecimal scaleFactor;
    private BigDecimal scaleOffset;
    private Boolean alarmEnabled;
    private BigDecimal alarmHigh;
    private BigDecimal alarmLow;
    private String collectField;
    private Integer pointRole;
    private String outputUnit;
    private Integer displayOrder;
    private Boolean enabled;
    private String remark;
}
