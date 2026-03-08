package cn.c2p.mes.module.backend.controller.admin.adminusergroup;

import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.constraints.*;
import jakarta.validation.*;
import jakarta.servlet.http.*;
import java.util.*;
import java.io.IOException;

import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

import cn.c2p.mes.framework.excel.core.util.ExcelUtils;

import cn.c2p.mes.framework.apilog.core.annotation.ApiAccessLog;
import static cn.c2p.mes.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.c2p.mes.module.backend.controller.admin.adminusergroup.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.adminusergroup.AdminUserGroupDO;
import cn.c2p.mes.module.backend.service.adminusergroup.AdminUserGroupService;

@Tag(name = "管理后台 - 保服管理员分组")
@RestController
@RequestMapping("/backend/admin-user-group")
@Validated
public class AdminUserGroupController {

    @Resource
    private AdminUserGroupService adminUserGroupService;

    @PostMapping("/create")
    @Operation(summary = "创建保服管理员分组")
    // @PreAuthorize("@ss.hasPermission('backend:admin-user-group:create')")
    public CommonResult<Integer> createAdminUserGroup(@Valid @RequestBody AdminUserGroupSaveReqVO createReqVO) {
        return success(adminUserGroupService.createAdminUserGroup(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新保服管理员分组")
    // @PreAuthorize("@ss.hasPermission('backend:admin-user-group:update')")
    public CommonResult<Boolean> updateAdminUserGroup(@Valid @RequestBody AdminUserGroupSaveReqVO updateReqVO) {
        adminUserGroupService.updateAdminUserGroup(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除保服管理员分组")
    @Parameter(name = "id", description = "编号", required = true)
    // @PreAuthorize("@ss.hasPermission('backend:admin-user-group:delete')")
    public CommonResult<Boolean> deleteAdminUserGroup(@RequestParam("id") Integer id) {
        adminUserGroupService.deleteAdminUserGroup(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得保服管理员分组")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    // @PreAuthorize("@ss.hasPermission('backend:admin-user-group:query')")
    public CommonResult<AdminUserGroupRespVO> getAdminUserGroup(@RequestParam("id") Integer id) {
        AdminUserGroupDO adminUserGroup = adminUserGroupService.getAdminUserGroup(id);
        return success(BeanUtils.toBean(adminUserGroup, AdminUserGroupRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得保服管理员分组分页")
    // @PreAuthorize("@ss.hasPermission('backend:admin-user-group:query')")
    public CommonResult<PageResult<AdminUserGroupRespVO>> getAdminUserGroupPage(@Valid AdminUserGroupPageReqVO pageReqVO) {
        PageResult<AdminUserGroupDO> pageResult = adminUserGroupService.getAdminUserGroupPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, AdminUserGroupRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出保服管理员分组 Excel")
    // @PreAuthorize("@ss.hasPermission('backend:admin-user-group:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportAdminUserGroupExcel(@Valid AdminUserGroupPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<AdminUserGroupDO> list = adminUserGroupService.getAdminUserGroupPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "保服管理员分组.xls", "数据", AdminUserGroupRespVO.class,
                        BeanUtils.toBean(list, AdminUserGroupRespVO.class));
    }

}