package cn.c2p.mes.module.system.controller.admin.dept.vo.dept;

import cn.c2p.mes.module.system.dal.dataobject.user.AdminUserDO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 子级部门创建/修改 Request VO")
@Data
public class DeptSonSaveReqVO {

    @Schema(description = "部门编号", example = "1024")
    private Long id;

    @Schema(description = "部门名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "财务部")
    @NotBlank(message = "部门名称不能为空")
    @Size(max = 30, message = "部门名称长度不能超过 30 个字符")
    private String name;

    @Schema(description = "部门简称", requiredMode = Schema.RequiredMode.REQUIRED, example = "财务")
    @NotEmpty(message = "部门简称不能为空")
    private String orgShortname;

    @Schema(description = "部门代码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "部门代码不能为空")
    private String orgCode;

    @Schema(description = "所属机构")
    @NotBlank(message = "所属机构不能为空")
    private String parentOrgId;

    @Schema(description = "负责人")
    private Long leaderUserId;

    @Schema(description = "上级部门 ID", example = "1024")
    private Long parentId;

    @Schema(description = "是否停用")
    private Integer isNotused;

    @Schema(description = "业务员列表")
    private List<Long> userIds;
}
