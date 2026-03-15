package cn.c2p.mes.module.mes.controller.admin.customfield;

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

import cn.c2p.mes.module.mes.controller.admin.customfield.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.customfield.CustomFieldDO;
import cn.c2p.mes.module.mes.service.customfield.CustomFieldService;

@Tag(name = "管理后台 - 自定义字段配置（各模块扩展字段定义）")
@RestController
@RequestMapping("/mes/custom-field")
@Validated
public class CustomFieldController {

    @Resource
    private CustomFieldService customFieldService;

    @PostMapping("/create")
    @Operation(summary = "创建自定义字段配置（各模块扩展字段定义）")
    @PreAuthorize("@ss.hasPermission('mes:custom-field:create')")
    public CommonResult<Long> createCustomField(@Valid @RequestBody CustomFieldSaveReqVO createReqVO) {
        return success(customFieldService.createCustomField(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新自定义字段配置（各模块扩展字段定义）")
    @PreAuthorize("@ss.hasPermission('mes:custom-field:update')")
    public CommonResult<Boolean> updateCustomField(@Valid @RequestBody CustomFieldSaveReqVO updateReqVO) {
        customFieldService.updateCustomField(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除自定义字段配置（各模块扩展字段定义）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:custom-field:delete')")
    public CommonResult<Boolean> deleteCustomField(@RequestParam("id") Long id) {
        customFieldService.deleteCustomField(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得自定义字段配置（各模块扩展字段定义）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('mes:custom-field:query')")
    public CommonResult<CustomFieldRespVO> getCustomField(@RequestParam("id") Long id) {
        CustomFieldDO customField = customFieldService.getCustomField(id);
        return success(BeanUtils.toBean(customField, CustomFieldRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得自定义字段配置（各模块扩展字段定义）分页")
    @PreAuthorize("@ss.hasPermission('mes:custom-field:query')")
    public CommonResult<PageResult<CustomFieldRespVO>> getCustomFieldPage(@Valid CustomFieldPageReqVO pageReqVO) {
        PageResult<CustomFieldDO> pageResult = customFieldService.getCustomFieldPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CustomFieldRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出自定义字段配置（各模块扩展字段定义） Excel")
    @PreAuthorize("@ss.hasPermission('mes:custom-field:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportCustomFieldExcel(@Valid CustomFieldPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CustomFieldDO> list = customFieldService.getCustomFieldPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "自定义字段配置（各模块扩展字段定义）.xls", "数据", CustomFieldRespVO.class,
                        BeanUtils.toBean(list, CustomFieldRespVO.class));
    }

}