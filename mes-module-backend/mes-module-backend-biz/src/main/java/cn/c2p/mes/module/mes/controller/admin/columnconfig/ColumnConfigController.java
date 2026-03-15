package cn.c2p.mes.module.mes.controller.admin.columnconfig;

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

import cn.c2p.mes.module.mes.controller.admin.columnconfig.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.columnconfig.ColumnConfigDO;
import cn.c2p.mes.module.mes.service.columnconfig.ColumnConfigService;

@Tag(name = "管理后台 - 列配置（用户级别）")
@RestController
@RequestMapping("/mes/column-config")
@Validated
public class ColumnConfigController {

    @Resource
    private ColumnConfigService columnConfigService;

    @PostMapping("/create")
    @Operation(summary = "创建列配置（用户级别）")
    @PreAuthorize("@ss.hasPermission('mes:column-config:create')")
    public CommonResult<Long> createColumnConfig(@Valid @RequestBody ColumnConfigSaveReqVO createReqVO) {
        return success(columnConfigService.createColumnConfig(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新列配置（用户级别）")
    @PreAuthorize("@ss.hasPermission('mes:column-config:update')")
    public CommonResult<Boolean> updateColumnConfig(@Valid @RequestBody ColumnConfigSaveReqVO updateReqVO) {
        columnConfigService.updateColumnConfig(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除列配置（用户级别）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:column-config:delete')")
    public CommonResult<Boolean> deleteColumnConfig(@RequestParam("id") Long id) {
        columnConfigService.deleteColumnConfig(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得列配置（用户级别）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('mes:column-config:query')")
    public CommonResult<ColumnConfigRespVO> getColumnConfig(@RequestParam("id") Long id) {
        ColumnConfigDO columnConfig = columnConfigService.getColumnConfig(id);
        return success(BeanUtils.toBean(columnConfig, ColumnConfigRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得列配置（用户级别）分页")
    @PreAuthorize("@ss.hasPermission('mes:column-config:query')")
    public CommonResult<PageResult<ColumnConfigRespVO>> getColumnConfigPage(@Valid ColumnConfigPageReqVO pageReqVO) {
        PageResult<ColumnConfigDO> pageResult = columnConfigService.getColumnConfigPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ColumnConfigRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出列配置（用户级别） Excel")
    @PreAuthorize("@ss.hasPermission('mes:column-config:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportColumnConfigExcel(@Valid ColumnConfigPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ColumnConfigDO> list = columnConfigService.getColumnConfigPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "列配置（用户级别）.xls", "数据", ColumnConfigRespVO.class,
                        BeanUtils.toBean(list, ColumnConfigRespVO.class));
    }

}