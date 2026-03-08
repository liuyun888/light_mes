package cn.c2p.mes.module.backend.controller.admin.adminupload;

import cn.c2p.mes.module.backend.controller.admin.adminuploadgroup.vo.MoveGroupReqVO;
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
import java.util.stream.Collectors;

import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

import cn.c2p.mes.framework.excel.core.util.ExcelUtils;

import cn.c2p.mes.framework.apilog.core.annotation.ApiAccessLog;
import static cn.c2p.mes.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.c2p.mes.module.backend.controller.admin.adminupload.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.adminupload.AdminUploadDO;
import cn.c2p.mes.module.backend.service.adminupload.AdminUploadService;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "管理后台 - 文件上传")
@RestController
@RequestMapping("/backend/admin-upload")
@Validated
public class AdminUploadController {

    @Resource
    private AdminUploadService adminUploadService;

    @PostMapping("/create")
    @Operation(summary = "创建文件上传")
    // @PreAuthorize("@ss.hasPermission('backend:admin-upload:create')")
    public CommonResult<Integer> createAdminUpload(@Valid @RequestBody AdminUploadSaveReqVO createReqVO) {
        return success(adminUploadService.createAdminUpload(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新文件上传")
    // @PreAuthorize("@ss.hasPermission('backend:admin-upload:update')")
    public CommonResult<Boolean> updateAdminUpload(@Valid @RequestBody AdminUploadSaveReqVO updateReqVO) {
        adminUploadService.updateAdminUpload(updateReqVO);
        return success(true);
    }

//    @DeleteMapping("/delete")
//    @Operation(summary = "删除文件上传")
//    @Parameter(name = "id", description = "编号", required = true)
//    @PreAuthorize("@ss.hasPermission('backend:admin-upload:delete')")
//    public CommonResult<Boolean> deleteAdminUpload(@RequestParam("id") Integer id) {
//        adminUploadService.deleteAdminUpload(id);
//        return success(true);
//    }

    @GetMapping("/get")
    @Operation(summary = "获得文件上传")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    // @PreAuthorize("@ss.hasPermission('backend:admin-upload:query')")
    public CommonResult<AdminUploadRespVO> getAdminUpload(@RequestParam("id") Integer id) {
        AdminUploadDO adminUpload = adminUploadService.getAdminUpload(id);
        return success(BeanUtils.toBean(adminUpload, AdminUploadRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得文件上传分页")
    // @PreAuthorize("@ss.hasPermission('backend:admin-upload:query')")
    public CommonResult<PageResult<AdminUploadRespVO>> getAdminUploadPage(@Valid AdminUploadPageReqVO pageReqVO) {
        PageResult<AdminUploadDO> pageResult = adminUploadService.getAdminUploadPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, AdminUploadRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出文件上传 Excel")
    // @PreAuthorize("@ss.hasPermission('backend:admin-upload:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportAdminUploadExcel(@Valid AdminUploadPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<AdminUploadDO> list = adminUploadService.getAdminUploadPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "文件上传.xls", "数据", AdminUploadRespVO.class,
                        BeanUtils.toBean(list, AdminUploadRespVO.class));
    }

    @PostMapping("/move")
    @Operation(summary = "移动文件到分组")
    // @PreAuthorize("@ss.hasPermission('backend:admin-upload-group:move')")
    public CommonResult<Boolean> moveToGroup(@RequestBody MoveGroupReqVO reqVO) {
        adminUploadService.updateBatchById(
                reqVO.getFileIds().stream()
                        .map(fileId -> {
                            AdminUploadDO upload = new AdminUploadDO();
                            upload.setId(fileId);
                            upload.setGid(reqVO.getGroupId());
                            return upload;
                        })
                        .collect(Collectors.toList())
        );
        return success(true);
    }


    /**
     * 上传文件
     */
    @PostMapping("/upload")
    @Operation(summary = "上传文件")
    // @PreAuthorize("@ss.hasPermission('backend:admin-upload:upload')")
    public CommonResult<Map<String, Object>> upload(@RequestParam("file") MultipartFile file,
                                                    AdminUploadSaveReqVO reqVO) throws IOException {
        Map<String, Object> result = adminUploadService.uploadFile(file, reqVO);
        return success(result);
    }

    /**
     * 浏览文件
     */
    @GetMapping("/browser")
    @Operation(summary = "浏览文件")
    // @PreAuthorize("@ss.hasPermission('backend:admin-upload:query')")
    public CommonResult<PageResult<AdminUploadRespVO>> browser(@Valid AdminUploadPageReqVO pageReqVO) {
        PageResult<AdminUploadDO> pageResult = adminUploadService.getBrowserPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, AdminUploadRespVO.class));
    }

    /**
     * 删除文件
     */
    @DeleteMapping("/delete")
    @Operation(summary = "删除文件")
    // @PreAuthorize("@ss.hasPermission('backend:admin-upload:delete')")
    public CommonResult<Boolean> delete(@RequestParam("ids") List<Long> ids) {
        adminUploadService.deleteFiles(ids);
        return success(true);
    }

//    /**
//     * 获取微信素材
//     */
//    @GetMapping("/material")
//    @Operation(summary = "获取微信素材")
//    @PreAuthorize("@ss.hasPermission('backend:admin-upload:material')")
//    public CommonResult<PageResult<WechatMaterialRespVO>> material(
//            @RequestParam(defaultValue = "image") String type,
//            @RequestParam(defaultValue = "1") Integer page) {
//        return success(adminUploadService.getMaterialList(type, page));
//    }


}