package cn.c2p.mes.module.mes.controller.admin.wageconfig;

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
import static cn.c2p.mes.framework.apilog.core.enums.OperateTypeEnum.DELETE;
import static cn.c2p.mes.framework.apilog.core.enums.OperateTypeEnum.EXPORT;

import cn.c2p.mes.module.mes.controller.admin.wageconfig.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.wageconfig.WageConfigDO;
import cn.c2p.mes.module.mes.service.wageconfig.WageConfigService;

@Tag(name = "管理后台 - 绩效工资配置（工价明细）")
@RestController
@RequestMapping("/mes/wage-config")
@Validated
public class WageConfigController {

    @Resource
    private WageConfigService wageConfigService;

    @PostMapping("/create")
    @Operation(summary = "创建绩效工资配置（工价明细）")
    @PreAuthorize("@ss.hasPermission('mes:wage-config:create')")
    public CommonResult<Long> createWageConfig(@Valid @RequestBody WageConfigSaveReqVO createReqVO) {
        return success(wageConfigService.createWageConfig(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新绩效工资配置（工价明细）")
    @PreAuthorize("@ss.hasPermission('mes:wage-config:update')")
    public CommonResult<Boolean> updateWageConfig(@Valid @RequestBody WageConfigSaveReqVO updateReqVO) {
        wageConfigService.updateWageConfig(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除绩效工资配置（工价明细）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:wage-config:delete')")
    public CommonResult<Boolean> deleteWageConfig(@RequestParam("id") Long id) {
        wageConfigService.deleteWageConfig(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得绩效工资配置（工价明细）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('mes:wage-config:query')")
    public CommonResult<WageConfigRespVO> getWageConfig(@RequestParam("id") Long id) {
        WageConfigDO wageConfig = wageConfigService.getWageConfig(id);
        return success(BeanUtils.toBean(wageConfig, WageConfigRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得绩效工资配置（工价明细）分页")
    @PreAuthorize("@ss.hasPermission('mes:wage-config:query')")
    public CommonResult<PageResult<WageConfigRespVO>> getWageConfigPage(@Valid WageConfigPageReqVO pageReqVO) {
        PageResult<WageConfigDO> pageResult = wageConfigService.getWageConfigPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, WageConfigRespVO.class));
    }

    @DeleteMapping("/delete-all")
    @Operation(summary = "清空全部工价配置（逻辑删除，与规则维度变更联动）")
    @PreAuthorize("@ss.hasPermission('mes:wage-config:delete')")
    @ApiAccessLog(operateType = DELETE)
    public CommonResult<Boolean> deleteAllWageConfig() {
        wageConfigService.deleteAllWageConfig();
        return success(true);
    }

    @PostMapping("/batch-import")
    @Operation(summary = "批量导入工价（逐条创建，失败行带原因）")
    @PreAuthorize("@ss.hasPermission('mes:wage-config:create')")
    public CommonResult<WageConfigBatchImportResultVO> batchImport(@Valid @RequestBody List<WageConfigSaveReqVO> rows) {
        return success(wageConfigService.batchImportWageConfig(rows));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出绩效工资配置（工价明细） Excel")
    @PreAuthorize("@ss.hasPermission('mes:wage-config:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportWageConfigExcel(@Valid WageConfigPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<WageConfigDO> list = wageConfigService.getWageConfigPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "绩效工资配置（工价明细）.xls", "数据", WageConfigRespVO.class,
                        BeanUtils.toBean(list, WageConfigRespVO.class));
    }

}