package cn.c2p.mes.module.system.controller.admin.usersdetail;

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

import cn.c2p.mes.module.system.controller.admin.usersdetail.vo.*;
import cn.c2p.mes.module.system.dal.dataobject.usersdetail.UsersDetailDO;
import cn.c2p.mes.module.system.service.usersdetail.UsersDetailService;

@Tag(name = "管理后台 - 保服管理员")
@RestController
@RequestMapping("/system/users-detail")
@Validated
public class UsersDetailController {

    @Resource
    private UsersDetailService usersDetailService;

    @PostMapping("/create")
    @Operation(summary = "创建保服管理员")
    // @PreAuthorize("@ss.hasPermission('system:users-detail:create')")
    public CommonResult<Long> createUsersDetail(@Valid @RequestBody UsersDetailSaveReqVO createReqVO) {
        return success(usersDetailService.createUsersDetail(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新保服管理员")
    // @PreAuthorize("@ss.hasPermission('system:users-detail:update')")
    public CommonResult<Boolean> updateUsersDetail(@Valid @RequestBody UsersDetailSaveReqVO updateReqVO) {
        usersDetailService.updateUsersDetail(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除保服管理员")
    @Parameter(name = "id", description = "编号", required = true)
    // @PreAuthorize("@ss.hasPermission('system:users-detail:delete')")
    public CommonResult<Boolean> deleteUsersDetail(@RequestParam("id") Long id) {
        usersDetailService.deleteUsersDetail(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得保服管理员")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
//    @PreAuthorize("@ss.hasPermission('system:users-detail:query')")
    public CommonResult<UsersDetailRespVO> getUsersDetail(@RequestParam("id") Long id) {
        UsersDetailDO usersDetail = usersDetailService.getUsersDetail(id);
        return success(BeanUtils.toBean(usersDetail, UsersDetailRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得保服管理员分页")
    // @PreAuthorize("@ss.hasPermission('system:users-detail:query')")
    public CommonResult<PageResult<UsersDetailRespVO>> getUsersDetailPage(@Valid UsersDetailPageReqVO pageReqVO) {
        PageResult<UsersDetailDO> pageResult = usersDetailService.getUsersDetailPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, UsersDetailRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出保服管理员 Excel")
    // @PreAuthorize("@ss.hasPermission('system:users-detail:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportUsersDetailExcel(@Valid UsersDetailPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<UsersDetailDO> list = usersDetailService.getUsersDetailPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "保服管理员.xls", "数据", UsersDetailRespVO.class,
                        BeanUtils.toBean(list, UsersDetailRespVO.class));
    }

}