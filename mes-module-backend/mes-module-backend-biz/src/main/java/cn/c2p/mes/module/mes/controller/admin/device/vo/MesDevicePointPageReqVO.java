package cn.c2p.mes.module.mes.controller.admin.device.vo;

import cn.c2p.mes.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class MesDevicePointPageReqVO extends PageParam {

    @Schema(description = "设备ID")
    private Long deviceId;
    private String pointName;
    private Integer pointRole;
}
