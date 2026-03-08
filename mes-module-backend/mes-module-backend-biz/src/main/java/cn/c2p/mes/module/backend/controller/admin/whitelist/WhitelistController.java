package cn.c2p.mes.module.backend.controller.admin.whitelist;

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

import java.time.Year;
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

import cn.c2p.mes.module.backend.controller.admin.whitelist.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.whitelist.WhitelistDO;
import cn.c2p.mes.module.backend.service.whitelist.WhitelistService;

@Tag(name = "管理后台 - ip白名单")
@RestController
@RequestMapping("/backend/whitelist")
@Validated
public class WhitelistController {

    @Resource
    private WhitelistService whitelistService;

    @PostMapping("/create")
    @Operation(summary = "创建ip白名单")
    @PreAuthorize("@ss.hasPermission('backend:whitelist:create')")
    @ApiAccessLog(operateType = CREATE)
    public CommonResult<Long> createWhitelist(@Valid @RequestBody WhitelistSaveReqVO createReqVO) {
        return success(whitelistService.createWhitelist(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新ip白名单")
    @PreAuthorize("@ss.hasPermission('backend:whitelist:update')")
    @ApiAccessLog(operateType = UPDATE)
    public CommonResult<Boolean> updateWhitelist(@Valid @RequestBody WhitelistSaveReqVO updateReqVO) {
        whitelistService.updateWhitelist(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除ip白名单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('backend:whitelist:delete')")
    @ApiAccessLog(operateType = DELETE)
    public CommonResult<Boolean> deleteWhitelist(@RequestParam("id") Long id) {
        whitelistService.deleteWhitelist(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得ip白名单")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('backend:whitelist:query')")
    public CommonResult<WhitelistRespVO> getWhitelist(@RequestParam("id") Long id) {
        WhitelistDO whitelist = whitelistService.getWhitelist(id);
        return success(BeanUtils.toBean(whitelist, WhitelistRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得ip白名单分页")
    @PreAuthorize("@ss.hasPermission('backend:whitelist:query')")
    public CommonResult<PageResult<WhitelistRespVO>> getWhitelistPage(@Valid WhitelistPageReqVO pageReqVO) {
        PageResult<WhitelistDO> pageResult = whitelistService.getWhitelistPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, WhitelistRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出ip白名单 Excel")
    @PreAuthorize("@ss.hasPermission('backend:whitelist:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportWhitelistExcel(@Valid WhitelistPageReqVO pageReqVO,
                                     HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<WhitelistDO> list = whitelistService.getWhitelistPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "ip白名单.xls", "数据", WhitelistRespVO.class,
                BeanUtils.toBean(list, WhitelistRespVO.class));
    }

    @GetMapping("/welcome")
    @Operation(summary = "首页统计（轻MES业务数据）")
    public CommonResult<IndexVO> getWelcome() {
        return success(whitelistService.getWelcomeData());
    }

}