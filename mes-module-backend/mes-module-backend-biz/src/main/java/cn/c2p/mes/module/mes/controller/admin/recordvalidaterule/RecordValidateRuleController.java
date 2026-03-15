package cn.c2p.mes.module.mes.controller.admin.recordvalidaterule;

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

import cn.c2p.mes.module.mes.controller.admin.recordvalidaterule.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.recordvalidaterule.RecordValidateRuleDO;
import cn.c2p.mes.module.mes.service.recordvalidaterule.RecordValidateRuleService;

@Tag(name = "管理后台 - 报工表单提交校验规则")
@RestController
@RequestMapping("/mes/record-validate-rule")
@Validated
public class RecordValidateRuleController {

    @Resource
    private RecordValidateRuleService recordValidateRuleService;

    @PostMapping("/create")
    @Operation(summary = "创建报工表单提交校验规则")
    @PreAuthorize("@ss.hasPermission('mes:record-validate-rule:create')")
    public CommonResult<Long> createRecordValidateRule(@Valid @RequestBody RecordValidateRuleSaveReqVO createReqVO) {
        return success(recordValidateRuleService.createRecordValidateRule(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新报工表单提交校验规则")
    @PreAuthorize("@ss.hasPermission('mes:record-validate-rule:update')")
    public CommonResult<Boolean> updateRecordValidateRule(@Valid @RequestBody RecordValidateRuleSaveReqVO updateReqVO) {
        recordValidateRuleService.updateRecordValidateRule(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除报工表单提交校验规则")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:record-validate-rule:delete')")
    public CommonResult<Boolean> deleteRecordValidateRule(@RequestParam("id") Long id) {
        recordValidateRuleService.deleteRecordValidateRule(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得报工表单提交校验规则")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('mes:record-validate-rule:query')")
    public CommonResult<RecordValidateRuleRespVO> getRecordValidateRule(@RequestParam("id") Long id) {
        RecordValidateRuleDO recordValidateRule = recordValidateRuleService.getRecordValidateRule(id);
        return success(BeanUtils.toBean(recordValidateRule, RecordValidateRuleRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得报工表单提交校验规则分页")
    @PreAuthorize("@ss.hasPermission('mes:record-validate-rule:query')")
    public CommonResult<PageResult<RecordValidateRuleRespVO>> getRecordValidateRulePage(@Valid RecordValidateRulePageReqVO pageReqVO) {
        PageResult<RecordValidateRuleDO> pageResult = recordValidateRuleService.getRecordValidateRulePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, RecordValidateRuleRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出报工表单提交校验规则 Excel")
    @PreAuthorize("@ss.hasPermission('mes:record-validate-rule:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportRecordValidateRuleExcel(@Valid RecordValidateRulePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<RecordValidateRuleDO> list = recordValidateRuleService.getRecordValidateRulePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "报工表单提交校验规则.xls", "数据", RecordValidateRuleRespVO.class,
                        BeanUtils.toBean(list, RecordValidateRuleRespVO.class));
    }

}