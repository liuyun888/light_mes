package cn.c2p.mes.module.mes.controller.admin.customformitem;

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

import cn.c2p.mes.module.mes.controller.admin.customformitem.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.customformitem.CustomFormItemDO;
import cn.c2p.mes.module.mes.service.customformitem.CustomFormItemService;

@Tag(name = "管理后台 - 自定义表单明细（每行对应一个工单）")
@RestController
@RequestMapping("/mes/custom-form-item")
@Validated
public class CustomFormItemController {

    @Resource
    private CustomFormItemService customFormItemService;

    @PostMapping("/create")
    @Operation(summary = "创建自定义表单明细（每行对应一个工单）")
    @PreAuthorize("@ss.hasPermission('mes:custom-form-item:create')")
    public CommonResult<Long> createCustomFormItem(@Valid @RequestBody CustomFormItemSaveReqVO createReqVO) {
        return success(customFormItemService.createCustomFormItem(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新自定义表单明细（每行对应一个工单）")
    @PreAuthorize("@ss.hasPermission('mes:custom-form-item:update')")
    public CommonResult<Boolean> updateCustomFormItem(@Valid @RequestBody CustomFormItemSaveReqVO updateReqVO) {
        customFormItemService.updateCustomFormItem(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除自定义表单明细（每行对应一个工单）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:custom-form-item:delete')")
    public CommonResult<Boolean> deleteCustomFormItem(@RequestParam("id") Long id) {
        customFormItemService.deleteCustomFormItem(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得自定义表单明细（每行对应一个工单）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('mes:custom-form-item:query')")
    public CommonResult<CustomFormItemRespVO> getCustomFormItem(@RequestParam("id") Long id) {
        CustomFormItemDO customFormItem = customFormItemService.getCustomFormItem(id);
        return success(BeanUtils.toBean(customFormItem, CustomFormItemRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得自定义表单明细（每行对应一个工单）分页")
    @PreAuthorize("@ss.hasPermission('mes:custom-form-item:query')")
    public CommonResult<PageResult<CustomFormItemRespVO>> getCustomFormItemPage(@Valid CustomFormItemPageReqVO pageReqVO) {
        PageResult<CustomFormItemDO> pageResult = customFormItemService.getCustomFormItemPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CustomFormItemRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出自定义表单明细（每行对应一个工单） Excel")
    @PreAuthorize("@ss.hasPermission('mes:custom-form-item:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportCustomFormItemExcel(@Valid CustomFormItemPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CustomFormItemDO> list = customFormItemService.getCustomFormItemPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "自定义表单明细（每行对应一个工单）.xls", "数据", CustomFormItemRespVO.class,
                        BeanUtils.toBean(list, CustomFormItemRespVO.class));
    }

}