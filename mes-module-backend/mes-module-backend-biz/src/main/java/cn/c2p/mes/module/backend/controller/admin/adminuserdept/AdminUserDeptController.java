package cn.c2p.mes.module.backend.controller.admin.adminuserdept;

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

import cn.c2p.mes.module.backend.controller.admin.adminuserdept.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.adminuserdept.AdminUserDeptDO;
import cn.c2p.mes.module.backend.service.adminuserdept.AdminUserDeptService;

@Tag(name = "管理后台 - 用户部门关系")
@RestController
@RequestMapping("/backend/admin-user-dept")
@Validated
public class AdminUserDeptController {

    @Resource
    private AdminUserDeptService adminUserDeptService;

    @PostMapping("/create")
    @Operation(summary = "创建用户部门关系")
    // @PreAuthorize("@ss.hasPermission('backend:admin-user-dept:create')")
    public CommonResult<Integer> createAdminUserDept(@Valid @RequestBody AdminUserDeptSaveReqVO createReqVO) {
        return success(adminUserDeptService.createAdminUserDept(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新用户部门关系")
    // @PreAuthorize("@ss.hasPermission('backend:admin-user-dept:update')")
    public CommonResult<Boolean> updateAdminUserDept(@Valid @RequestBody AdminUserDeptSaveReqVO updateReqVO) {
        adminUserDeptService.updateAdminUserDept(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除用户部门关系")
    @Parameter(name = "id", description = "编号", required = true)
    // @PreAuthorize("@ss.hasPermission('backend:admin-user-dept:delete')")
    public CommonResult<Boolean> deleteAdminUserDept(@RequestParam("id") Integer id) {
        adminUserDeptService.deleteAdminUserDept(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得用户部门关系")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    // @PreAuthorize("@ss.hasPermission('backend:admin-user-dept:query')")
    public CommonResult<AdminUserDeptRespVO> getAdminUserDept(@RequestParam("id") Integer id) {
        AdminUserDeptDO adminUserDept = adminUserDeptService.getAdminUserDept(id);
        return success(BeanUtils.toBean(adminUserDept, AdminUserDeptRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得用户部门关系分页")
    // @PreAuthorize("@ss.hasPermission('backend:admin-user-dept:query')")
    public CommonResult<PageResult<AdminUserDeptRespVO>> getAdminUserDeptPage(@Valid AdminUserDeptPageReqVO pageReqVO) {
        PageResult<AdminUserDeptDO> pageResult = adminUserDeptService.getAdminUserDeptPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, AdminUserDeptRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出用户部门关系 Excel")
    // @PreAuthorize("@ss.hasPermission('backend:admin-user-dept:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportAdminUserDeptExcel(@Valid AdminUserDeptPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<AdminUserDeptDO> list = adminUserDeptService.getAdminUserDeptPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "用户部门关系.xls", "数据", AdminUserDeptRespVO.class,
                        BeanUtils.toBean(list, AdminUserDeptRespVO.class));
    }

}