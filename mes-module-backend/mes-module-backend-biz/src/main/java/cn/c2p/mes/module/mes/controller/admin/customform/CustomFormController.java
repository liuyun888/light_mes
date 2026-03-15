package cn.c2p.mes.module.mes.controller.admin.customform;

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

import cn.c2p.mes.module.mes.controller.admin.customform.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.customform.CustomFormDO;
import cn.c2p.mes.module.mes.service.customform.CustomFormService;

@Tag(name = "管理后台 - 自定义表单单据（批量工单来源）")
@RestController
@RequestMapping("/mes/custom-form")
@Validated
public class CustomFormController {

    @Resource
    private CustomFormService customFormService;

    @PostMapping("/create")
    @Operation(summary = "创建自定义表单单据（批量工单来源）")
    @PreAuthorize("@ss.hasPermission('mes:custom-form:create')")
    public CommonResult<Long> createCustomForm(@Valid @RequestBody CustomFormSaveReqVO createReqVO) {
        return success(customFormService.createCustomForm(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新自定义表单单据（批量工单来源）")
    @PreAuthorize("@ss.hasPermission('mes:custom-form:update')")
    public CommonResult<Boolean> updateCustomForm(@Valid @RequestBody CustomFormSaveReqVO updateReqVO) {
        customFormService.updateCustomForm(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除自定义表单单据（批量工单来源）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:custom-form:delete')")
    public CommonResult<Boolean> deleteCustomForm(@RequestParam("id") Long id) {
        customFormService.deleteCustomForm(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得自定义表单单据（批量工单来源）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('mes:custom-form:query')")
    public CommonResult<CustomFormRespVO> getCustomForm(@RequestParam("id") Long id) {
        CustomFormDO customForm = customFormService.getCustomForm(id);
        return success(BeanUtils.toBean(customForm, CustomFormRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得自定义表单单据（批量工单来源）分页")
    @PreAuthorize("@ss.hasPermission('mes:custom-form:query')")
    public CommonResult<PageResult<CustomFormRespVO>> getCustomFormPage(@Valid CustomFormPageReqVO pageReqVO) {
        PageResult<CustomFormDO> pageResult = customFormService.getCustomFormPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CustomFormRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出自定义表单单据（批量工单来源） Excel")
    @PreAuthorize("@ss.hasPermission('mes:custom-form:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportCustomFormExcel(@Valid CustomFormPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CustomFormDO> list = customFormService.getCustomFormPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "自定义表单单据（批量工单来源）.xls", "数据", CustomFormRespVO.class,
                        BeanUtils.toBean(list, CustomFormRespVO.class));
    }

}