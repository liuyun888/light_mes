package cn.c2p.mes.module.mes.controller.admin.device.vo;

import cn.c2p.mes.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class MesDevicePageReqVO extends PageParam {

    @Schema(description = "设备名称")
    private String name;
    @Schema(description = "设备编号")
    private String code;
    @Schema(description = "0停用 1启用")
    private Integer status;
    @Schema(description = "车间")
    private String workshop;
}
