package cn.c2p.mes.module.backend.controller.admin.displaycolumns;

import cn.c2p.mes.framework.apilog.core.annotation.ApiAccessLog;
import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.framework.excel.core.util.ExcelUtils;
import cn.c2p.mes.module.backend.controller.admin.displaycolumns.vo.DisplayColumnsPageReqVO;
import cn.c2p.mes.module.backend.controller.admin.displaycolumns.vo.DisplayColumnsRespVO;
import cn.c2p.mes.module.backend.controller.admin.displaycolumns.vo.DisplayColumnsSaveReqVO;
import cn.c2p.mes.module.backend.dal.dataobject.displaycolumns.DisplayColumnsDO;
import cn.c2p.mes.module.backend.service.displaycolumns.DisplayColumnsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

import static cn.c2p.mes.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 用户显示列设置")
@RestController
@RequestMapping("/backend/display-columns")
@Validated
public class DisplayColumnsController {

    @Resource
    private DisplayColumnsService displayColumnsService;

    @PostMapping("/create")
    @Operation(summary = "创建用户显示列设置")
    // @PreAuthorize("@ss.hasPermission('backend:display-columns:create')")
    public CommonResult<Long> createDisplayColumns(@Valid @RequestBody DisplayColumnsSaveReqVO createReqVO) {
        return success(displayColumnsService.createDisplayColumns(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新用户显示列设置")
    // @PreAuthorize("@ss.hasPermission('backend:display-columns:update')")
    public CommonResult<Boolean> updateDisplayColumns(@Valid @RequestBody DisplayColumnsSaveReqVO updateReqVO) {
        displayColumnsService.updateDisplayColumns(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除用户显示列设置")
    @Parameter(name = "id", description = "编号", required = true)
    // @PreAuthorize("@ss.hasPermission('backend:display-columns:delete')")
    public CommonResult<Boolean> deleteDisplayColumns(@RequestParam("id") Long id) {
        displayColumnsService.deleteDisplayColumns(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得用户显示列设置")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    // @PreAuthorize("@ss.hasPermission('backend:display-columns:query')")
    public CommonResult<DisplayColumnsRespVO> getDisplayColumns(@RequestParam("id") Long id) {
        DisplayColumnsDO displayColumns = displayColumnsService.getDisplayColumns(id);
        return success(BeanUtils.toBean(displayColumns, DisplayColumnsRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得用户显示列设置分页")
    // @PreAuthorize("@ss.hasPermission('backend:display-columns:query')")
    public CommonResult<PageResult<DisplayColumnsRespVO>> getDisplayColumnsPage(@Valid DisplayColumnsPageReqVO pageReqVO) {
        PageResult<DisplayColumnsDO> pageResult = displayColumnsService.getDisplayColumnsPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, DisplayColumnsRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出用户显示列设置 Excel")
    // @PreAuthorize("@ss.hasPermission('backend:display-columns:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportDisplayColumnsExcel(@Valid DisplayColumnsPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DisplayColumnsDO> list = displayColumnsService.getDisplayColumnsPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "用户显示列设置.xls", "数据", DisplayColumnsRespVO.class,
                        BeanUtils.toBean(list, DisplayColumnsRespVO.class));
    }

    //-----------------------------------------------------------------------
    @PostMapping("/save")
    @Operation(summary = "保存用户显示列设置")
    public CommonResult<Boolean> saveDisplayColumns(@Valid @RequestBody DisplayColumnsSaveReqVO createReqVO) {
        displayColumnsService.saveDisplayColumns(createReqVO);
        return success(true);
    }

    @GetMapping("/get-display-columns")
    @Operation(summary = "获得用户显示列设置")
    public CommonResult<DisplayColumnsRespVO> getDisplayColumns(
            @Parameter(description = "api_key", required = true)
            @RequestParam("apiKey") String apiKey
    ) {
        DisplayColumnsRespVO displayColumns = displayColumnsService.getDisplayColumnsByKey(apiKey);
        return success(displayColumns);
    }

}