package cn.c2p.mes.module.mes.controller.admin.customformconfig;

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

import cn.c2p.mes.module.mes.controller.admin.customformconfig.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.customformconfig.CustomFormConfigDO;
import cn.c2p.mes.module.mes.service.customformconfig.CustomFormConfigService;

@Tag(name = "管理后台 - 自定义表单配置（功能开关）")
@RestController
@RequestMapping("/mes/custom-form-config")
@Validated
public class CustomFormConfigController {

    @Resource
    private CustomFormConfigService customFormConfigService;

    @PostMapping("/create")
    @Operation(summary = "创建自定义表单配置（功能开关）")
    @PreAuthorize("@ss.hasPermission('mes:custom-form-config:create')")
    public CommonResult<Long> createCustomFormConfig(@Valid @RequestBody CustomFormConfigSaveReqVO createReqVO) {
        return success(customFormConfigService.createCustomFormConfig(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新自定义表单配置（功能开关）")
    @PreAuthorize("@ss.hasPermission('mes:custom-form-config:update')")
    public CommonResult<Boolean> updateCustomFormConfig(@Valid @RequestBody CustomFormConfigSaveReqVO updateReqVO) {
        customFormConfigService.updateCustomFormConfig(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除自定义表单配置（功能开关）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:custom-form-config:delete')")
    public CommonResult<Boolean> deleteCustomFormConfig(@RequestParam("id") Long id) {
        customFormConfigService.deleteCustomFormConfig(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得自定义表单配置（功能开关）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('mes:custom-form-config:query')")
    public CommonResult<CustomFormConfigRespVO> getCustomFormConfig(@RequestParam("id") Long id) {
        CustomFormConfigDO customFormConfig = customFormConfigService.getCustomFormConfig(id);
        return success(BeanUtils.toBean(customFormConfig, CustomFormConfigRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得自定义表单配置（功能开关）分页")
    @PreAuthorize("@ss.hasPermission('mes:custom-form-config:query')")
    public CommonResult<PageResult<CustomFormConfigRespVO>> getCustomFormConfigPage(@Valid CustomFormConfigPageReqVO pageReqVO) {
        PageResult<CustomFormConfigDO> pageResult = customFormConfigService.getCustomFormConfigPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CustomFormConfigRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出自定义表单配置（功能开关） Excel")
    @PreAuthorize("@ss.hasPermission('mes:custom-form-config:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportCustomFormConfigExcel(@Valid CustomFormConfigPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CustomFormConfigDO> list = customFormConfigService.getCustomFormConfigPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "自定义表单配置（功能开关）.xls", "数据", CustomFormConfigRespVO.class,
                        BeanUtils.toBean(list, CustomFormConfigRespVO.class));
    }

}