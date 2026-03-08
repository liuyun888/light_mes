package cn.c2p.mes.module.backend.controller.admin.adminnotice;

import jakarta.annotation.security.PermitAll;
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

import cn.c2p.mes.module.backend.controller.admin.adminnotice.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.adminnotice.AdminNoticeDO;
import cn.c2p.mes.module.backend.service.adminnotice.AdminNoticeService;

@Tag(name = "管理后台 - 消息通知")
@RestController
@RequestMapping("/backend/admin-notice")
@Validated
public class AdminNoticeController {

    @Resource
    private AdminNoticeService adminNoticeService;

    @PostMapping("/create")
    @Operation(summary = "创建消息通知")
    // @PreAuthorize("@ss.hasPermission('backend:admin-notice:create')")
    public CommonResult<Integer> createAdminNotice(@Valid @RequestBody AdminNoticeSaveReqVO createReqVO) {
        return success(adminNoticeService.createAdminNotice(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新消息通知")
    // @PreAuthorize("@ss.hasPermission('backend:admin-notice:update')")
    public CommonResult<Boolean> updateAdminNotice(@Valid @RequestBody AdminNoticeSaveReqVO updateReqVO) {
        adminNoticeService.updateAdminNotice(updateReqVO);
        return success(true);
    }

    @PutMapping("/update-all")
    @Operation(summary = "全部已读")
//    @PreAuthorize("@ss.hasPermission('backend:admin-notice:update')")
    public CommonResult<Boolean> updateAll() {
        adminNoticeService.updateAll();
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除消息通知")
    @Parameter(name = "id", description = "编号", required = true)
    // @PreAuthorize("@ss.hasPermission('backend:admin-notice:delete')")
    public CommonResult<Boolean> deleteAdminNotice(@RequestParam("id") Integer id) {
        adminNoticeService.deleteAdminNotice(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得消息通知")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
//    @PreAuthorize("@ss.hasPermission('backend:admin-notice:query')")
    public CommonResult<AdminNoticeRespVO> getAdminNotice(@RequestParam("id") Integer id) {
        AdminNoticeDO adminNotice = adminNoticeService.getAdminNotice(id);
        return success(BeanUtils.toBean(adminNotice, AdminNoticeRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得消息通知分页")
    @PermitAll
//    @PreAuthorize("@ss.hasPermission('backend:admin-notice:query')")
    public CommonResult<PageResult<AdminNoticeRespVO>> getAdminNoticePage(@Valid AdminNoticePageReqVO pageReqVO) {
        PageResult<AdminNoticeDO> pageResult = adminNoticeService.getAdminNoticePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, AdminNoticeRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出消息通知 Excel")
    // @PreAuthorize("@ss.hasPermission('backend:admin-notice:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportAdminNoticeExcel(@Valid AdminNoticePageReqVO pageReqVO,
                                       HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<AdminNoticeDO> list = adminNoticeService.getAdminNoticePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "消息通知.xls", "数据", AdminNoticeRespVO.class,
                BeanUtils.toBean(list, AdminNoticeRespVO.class));
    }

    @DeleteMapping("/delete-all")
    @Operation(summary = "批量删除消息通知")
    @Parameter(name = "id", description = "编号", required = true)
    // @PreAuthorize("@ss.hasPermission('backend:admin-notice:delete')")
    public CommonResult<Boolean> deleteAll(@RequestParam("ids") String ids) {
        adminNoticeService.deleteAll(ids);
        return success(true);
    }
}