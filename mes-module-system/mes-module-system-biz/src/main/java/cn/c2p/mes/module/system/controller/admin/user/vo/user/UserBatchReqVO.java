package cn.c2p.mes.module.system.controller.admin.user.vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
public class UserBatchReqVO {

    @Schema(description = "ID列表")
    private List<Long> ids;

    @Schema(description = "部门ID")
    private Long deptId;

}
