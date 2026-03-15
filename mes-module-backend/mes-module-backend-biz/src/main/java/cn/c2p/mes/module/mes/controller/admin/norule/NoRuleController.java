package cn.c2p.mes.module.mes.controller.admin.norule;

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

import cn.c2p.mes.module.mes.controller.admin.norule.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.norule.NoRuleDO;
import cn.c2p.mes.module.mes.service.norule.NoRuleService;

@Tag(name = "管理后台 - 编号规则配置")
@RestController
@RequestMapping("/mes/no-rule")
@Validated
public class NoRuleController {

    @Resource
    private NoRuleService noRuleService;

    @PostMapping("/create")
    @Operation(summary = "创建编号规则配置")
    @PreAuthorize("@ss.hasPermission('mes:no-rule:create')")
    public CommonResult<Long> createNoRule(@Valid @RequestBody NoRuleSaveReqVO createReqVO) {
        return success(noRuleService.createNoRule(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新编号规则配置")
    @PreAuthorize("@ss.hasPermission('mes:no-rule:update')")
    public CommonResult<Boolean> updateNoRule(@Valid @RequestBody NoRuleSaveReqVO updateReqVO) {
        noRuleService.updateNoRule(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除编号规则配置")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:no-rule:delete')")
    public CommonResult<Boolean> deleteNoRule(@RequestParam("id") Long id) {
        noRuleService.deleteNoRule(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得编号规则配置")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('mes:no-rule:query')")
    public CommonResult<NoRuleRespVO> getNoRule(@RequestParam("id") Long id) {
        NoRuleDO noRule = noRuleService.getNoRule(id);
        return success(BeanUtils.toBean(noRule, NoRuleRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得编号规则配置分页")
    @PreAuthorize("@ss.hasPermission('mes:no-rule:query')")
    public CommonResult<PageResult<NoRuleRespVO>> getNoRulePage(@Valid NoRulePageReqVO pageReqVO) {
        PageResult<NoRuleDO> pageResult = noRuleService.getNoRulePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, NoRuleRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出编号规则配置 Excel")
    @PreAuthorize("@ss.hasPermission('mes:no-rule:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportNoRuleExcel(@Valid NoRulePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<NoRuleDO> list = noRuleService.getNoRulePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "编号规则配置.xls", "数据", NoRuleRespVO.class,
                        BeanUtils.toBean(list, NoRuleRespVO.class));
    }

}