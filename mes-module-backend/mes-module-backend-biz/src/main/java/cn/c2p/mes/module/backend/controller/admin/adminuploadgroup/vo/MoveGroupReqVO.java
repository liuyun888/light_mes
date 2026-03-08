package cn.c2p.mes.module.backend.controller.admin.adminuploadgroup.vo;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class MoveGroupReqVO {

    /**
     * 文件ID列表
     */
    @NotEmpty(message = "文件ID不能为空")
    private List<Integer> fileIds;

    /**
     * 目标分组ID
     */
    @NotNull(message = "目标分组ID不能为空")
    private Integer groupId;

}
