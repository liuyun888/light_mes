package cn.c2p.mes.module.mes.controller.admin.filterscheme;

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

import cn.c2p.mes.module.mes.controller.admin.filterscheme.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.filterscheme.FilterSchemeDO;
import cn.c2p.mes.module.mes.service.filterscheme.FilterSchemeService;

@Tag(name = "管理后台 - 筛选方案（APP端数据可见范围控制）")
@RestController
@RequestMapping("/mes/filter-scheme")
@Validated
public class FilterSchemeController {

    @Resource
    private FilterSchemeService filterSchemeService;

    @PostMapping("/create")
    @Operation(summary = "创建筛选方案（APP端数据可见范围控制）")
    @PreAuthorize("@ss.hasPermission('mes:filter-scheme:create')")
    public CommonResult<Long> createFilterScheme(@Valid @RequestBody FilterSchemeSaveReqVO createReqVO) {
        return success(filterSchemeService.createFilterScheme(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新筛选方案（APP端数据可见范围控制）")
    @PreAuthorize("@ss.hasPermission('mes:filter-scheme:update')")
    public CommonResult<Boolean> updateFilterScheme(@Valid @RequestBody FilterSchemeSaveReqVO updateReqVO) {
        filterSchemeService.updateFilterScheme(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除筛选方案（APP端数据可见范围控制）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:filter-scheme:delete')")
    public CommonResult<Boolean> deleteFilterScheme(@RequestParam("id") Long id) {
        filterSchemeService.deleteFilterScheme(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得筛选方案（APP端数据可见范围控制）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('mes:filter-scheme:query')")
    public CommonResult<FilterSchemeRespVO> getFilterScheme(@RequestParam("id") Long id) {
        FilterSchemeDO filterScheme = filterSchemeService.getFilterScheme(id);
        return success(BeanUtils.toBean(filterScheme, FilterSchemeRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得筛选方案（APP端数据可见范围控制）分页")
    @PreAuthorize("@ss.hasPermission('mes:filter-scheme:query')")
    public CommonResult<PageResult<FilterSchemeRespVO>> getFilterSchemePage(@Valid FilterSchemePageReqVO pageReqVO) {
        PageResult<FilterSchemeDO> pageResult = filterSchemeService.getFilterSchemePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, FilterSchemeRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出筛选方案（APP端数据可见范围控制） Excel")
    @PreAuthorize("@ss.hasPermission('mes:filter-scheme:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportFilterSchemeExcel(@Valid FilterSchemePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<FilterSchemeDO> list = filterSchemeService.getFilterSchemePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "筛选方案（APP端数据可见范围控制）.xls", "数据", FilterSchemeRespVO.class,
                        BeanUtils.toBean(list, FilterSchemeRespVO.class));
    }

}