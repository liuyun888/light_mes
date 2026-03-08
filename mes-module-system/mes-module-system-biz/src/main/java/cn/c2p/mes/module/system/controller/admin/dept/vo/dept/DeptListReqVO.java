package cn.c2p.mes.module.system.controller.admin.dept.vo.dept;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "管理后台 - 部门列表 Request VO")
@Data
public class DeptListReqVO {

    @Schema(description = "部门名称，模糊匹配", example = "青民")
    private String name;

    @Schema(description = "展示状态，参见 CommonStatusEnum 枚举类", example = "1")
    private Integer status;

    @Schema(description = "机构部门标识 0机构 1部门")
    private Integer orgDeptFlag;

    @Schema(description = "机构Id")
    private Long parentOrgId;

    @Schema(description = "机构简称")
    private String orgShortName;

    @Schema(description = "机构id集合")
    private List<Long> deptIdList = new ArrayList<>();

}
