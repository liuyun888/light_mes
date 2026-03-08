package cn.c2p.mes.module.backend.controller.admin.adminuploadgroup;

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

import cn.c2p.mes.module.backend.controller.admin.adminuploadgroup.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.adminuploadgroup.AdminUploadGroupDO;
import cn.c2p.mes.module.backend.service.adminuploadgroup.AdminUploadGroupService;

@Tag(name = "管理后台 - 文件上传分组")
@RestController
@RequestMapping("/backend/admin-upload-group")
@Validated
public class AdminUploadGroupController {

    @Resource
    private AdminUploadGroupService adminUploadGroupService;

    @PostMapping("/create")
    @Operation(summary = "创建文件上传分组")
    // @PreAuthorize("@ss.hasPermission('backend:admin-upload-group:create')")
    public CommonResult<Integer> createAdminUploadGroup(@Valid @RequestBody AdminUploadGroupSaveReqVO createReqVO) {
        return success(adminUploadGroupService.createAdminUploadGroup(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新文件上传分组")
    // @PreAuthorize("@ss.hasPermission('backend:admin-upload-group:update')")
    public CommonResult<Boolean> updateAdminUploadGroup(@Valid @RequestBody AdminUploadGroupSaveReqVO updateReqVO) {
        adminUploadGroupService.updateAdminUploadGroup(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除文件上传分组")
    @Parameter(name = "id", description = "编号", required = true)
    // @PreAuthorize("@ss.hasPermission('backend:admin-upload-group:delete')")
    public CommonResult<Boolean> deleteAdminUploadGroup(@RequestParam("id") Integer id) {
        adminUploadGroupService.deleteAdminUploadGroup(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得文件上传分组")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    // @PreAuthorize("@ss.hasPermission('backend:admin-upload-group:query')")
    public CommonResult<AdminUploadGroupRespVO> getAdminUploadGroup(@RequestParam("id") Integer id) {
        AdminUploadGroupDO adminUploadGroup = adminUploadGroupService.getAdminUploadGroup(id);
        return success(BeanUtils.toBean(adminUploadGroup, AdminUploadGroupRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得文件上传分组分页")
    // @PreAuthorize("@ss.hasPermission('backend:admin-upload-group:query')")
    public CommonResult<PageResult<AdminUploadGroupRespVO>> getAdminUploadGroupPage(@Valid AdminUploadGroupPageReqVO pageReqVO) {
        PageResult<AdminUploadGroupDO> pageResult = adminUploadGroupService.getAdminUploadGroupPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, AdminUploadGroupRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出文件上传分组 Excel")
    // @PreAuthorize("@ss.hasPermission('backend:admin-upload-group:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportAdminUploadGroupExcel(@Valid AdminUploadGroupPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<AdminUploadGroupDO> list = adminUploadGroupService.getAdminUploadGroupPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "文件上传分组.xls", "数据", AdminUploadGroupRespVO.class,
                        BeanUtils.toBean(list, AdminUploadGroupRespVO.class));
    }

}