package cn.c2p.mes.module.mes.controller.admin.userext;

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

import cn.c2p.mes.module.mes.controller.admin.userext.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.userext.UserExtDO;
import cn.c2p.mes.module.mes.service.userext.UserExtService;

@Tag(name = "管理后台 - MES用户扩展信息（虚拟用户/权限覆盖）")
@RestController
@RequestMapping("/mes/user-ext")
@Validated
public class UserExtController {

    @Resource
    private UserExtService userExtService;

    @PostMapping("/create")
    @Operation(summary = "创建MES用户扩展信息（虚拟用户/权限覆盖）")
    @PreAuthorize("@ss.hasPermission('mes:user-ext:create')")
    public CommonResult<Long> createUserExt(@Valid @RequestBody UserExtSaveReqVO createReqVO) {
        return success(userExtService.createUserExt(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新MES用户扩展信息（虚拟用户/权限覆盖）")
    @PreAuthorize("@ss.hasPermission('mes:user-ext:update')")
    public CommonResult<Boolean> updateUserExt(@Valid @RequestBody UserExtSaveReqVO updateReqVO) {
        userExtService.updateUserExt(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除MES用户扩展信息（虚拟用户/权限覆盖）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:user-ext:delete')")
    public CommonResult<Boolean> deleteUserExt(@RequestParam("id") Long id) {
        userExtService.deleteUserExt(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得MES用户扩展信息（虚拟用户/权限覆盖）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('mes:user-ext:query')")
    public CommonResult<UserExtRespVO> getUserExt(@RequestParam("id") Long id) {
        UserExtDO userExt = userExtService.getUserExt(id);
        return success(BeanUtils.toBean(userExt, UserExtRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得MES用户扩展信息（虚拟用户/权限覆盖）分页")
    @PreAuthorize("@ss.hasPermission('mes:user-ext:query')")
    public CommonResult<PageResult<UserExtRespVO>> getUserExtPage(@Valid UserExtPageReqVO pageReqVO) {
        PageResult<UserExtDO> pageResult = userExtService.getUserExtPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, UserExtRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出MES用户扩展信息（虚拟用户/权限覆盖） Excel")
    @PreAuthorize("@ss.hasPermission('mes:user-ext:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportUserExtExcel(@Valid UserExtPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<UserExtDO> list = userExtService.getUserExtPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "MES用户扩展信息（虚拟用户/权限覆盖）.xls", "数据", UserExtRespVO.class,
                        BeanUtils.toBean(list, UserExtRespVO.class));
    }

}