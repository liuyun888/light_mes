package cn.c2p.mes.module.backend.controller.admin.taxconfig;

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
import java.math.BigDecimal;

import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

import cn.c2p.mes.framework.excel.core.util.ExcelUtils;

import cn.c2p.mes.framework.apilog.core.annotation.ApiAccessLog;
import static cn.c2p.mes.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.c2p.mes.framework.apilog.core.enums.OperateTypeEnum.IMPORT;

import cn.c2p.mes.module.backend.controller.admin.taxconfig.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.taxconfig.TaxConfigDO;
import cn.c2p.mes.module.backend.service.taxconfig.TaxConfigService;

@Tag(name = "管理后台 - 轻MES-个税配置")
@RestController
@RequestMapping("/backend/tax-config")
@Validated
public class TaxConfigController {

    @Resource
    private TaxConfigService taxConfigService;

    @PostMapping("/create")
    @Operation(summary = "创建轻MES-个税配置")
    @PreAuthorize("@ss.hasPermission('backend:tax-config:create')")
    public CommonResult<Long> createTaxConfig(@Valid @RequestBody TaxConfigSaveReqVO createReqVO) {
        return success(taxConfigService.createTaxConfig(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新轻MES-个税配置")
    @PreAuthorize("@ss.hasPermission('backend:tax-config:update')")
    public CommonResult<Boolean> updateTaxConfig(@Valid @RequestBody TaxConfigSaveReqVO updateReqVO) {
        taxConfigService.updateTaxConfig(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除轻MES-个税配置")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('backend:tax-config:delete')")
    public CommonResult<Boolean> deleteTaxConfig(@RequestParam("id") Long id) {
        taxConfigService.deleteTaxConfig(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得轻MES-个税配置")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('backend:tax-config:query')")
    public CommonResult<TaxConfigRespVO> getTaxConfig(@RequestParam("id") Long id) {
        TaxConfigDO taxConfig = taxConfigService.getTaxConfig(id);
        return success(BeanUtils.toBean(taxConfig, TaxConfigRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得轻MES-个税配置分页")
    @PreAuthorize("@ss.hasPermission('backend:tax-config:query')")
    public CommonResult<PageResult<TaxConfigRespVO>> getTaxConfigPage(@Valid TaxConfigPageReqVO pageReqVO) {
        PageResult<TaxConfigDO> pageResult = taxConfigService.getTaxConfigPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, TaxConfigRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出轻MES-个税配置 Excel")
    @PreAuthorize("@ss.hasPermission('backend:tax-config:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportTaxConfigExcel(@Valid TaxConfigPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<TaxConfigDO> list = taxConfigService.getTaxConfigPage(pageReqVO).getList();
        ExcelUtils.write(response, "轻MES-个税配置.xls", "数据", TaxConfigRespVO.class,
                        BeanUtils.toBean(list, TaxConfigRespVO.class));
    }

    @GetMapping("/get-import-template")
    @Operation(summary = "获得个税配置导入模板")
    @PreAuthorize("@ss.hasPermission('backend:tax-config:query')")
    public void getImportTemplate(HttpServletResponse response) throws IOException {
        TaxConfigImportExcelVO demo = new TaxConfigImportExcelVO();
        demo.setMinAmount(new BigDecimal("0"));
        demo.setMaxAmount(new BigDecimal("3000"));
        demo.setTaxRate(new BigDecimal("3"));
        demo.setQuickDeduction(new BigDecimal("0"));
        demo.setEffectiveDate(java.time.LocalDate.now());
        ExcelUtils.write(response, "个税配置导入模板.xls", "个税配置", TaxConfigImportExcelVO.class,
                Collections.singletonList(demo));
    }

    @PostMapping("/import")
    @Operation(summary = "导入个税配置")
    @Parameter(name = "file", description = "Excel 文件", required = true)
    @PreAuthorize("@ss.hasPermission('backend:tax-config:create')")
    @ApiAccessLog(operateType = IMPORT)
    public CommonResult<Integer> importTaxConfig(@RequestParam("file") org.springframework.web.multipart.MultipartFile file) throws IOException {
        List<TaxConfigImportExcelVO> list = ExcelUtils.read(file, TaxConfigImportExcelVO.class);
        int count = taxConfigService.importTaxConfigList(list);
        return success(count);
    }

}