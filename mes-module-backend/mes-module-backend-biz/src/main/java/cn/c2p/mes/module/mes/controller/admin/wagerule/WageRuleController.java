package cn.c2p.mes.module.mes.controller.admin.wagerule;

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

import cn.c2p.mes.module.mes.controller.admin.wagerule.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.wagerule.WageRuleDO;
import cn.c2p.mes.module.mes.service.wagerule.WageRuleService;

@Tag(name = "管理后台 - 绩效工资匹配规则")
@RestController
@RequestMapping("/mes/wage-rule")
@Validated
public class WageRuleController {

    @Resource
    private WageRuleService wageRuleService;

    @PostMapping("/create")
    @Operation(summary = "创建绩效工资匹配规则")
    @PreAuthorize("@ss.hasPermission('mes:wage-rule:create')")
    public CommonResult<Long> createWageRule(@Valid @RequestBody WageRuleSaveReqVO createReqVO) {
        return success(wageRuleService.createWageRule(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新绩效工资匹配规则")
    @PreAuthorize("@ss.hasPermission('mes:wage-rule:update')")
    public CommonResult<Boolean> updateWageRule(@Valid @RequestBody WageRuleSaveReqVO updateReqVO) {
        wageRuleService.updateWageRule(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除绩效工资匹配规则")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:wage-rule:delete')")
    public CommonResult<Boolean> deleteWageRule(@RequestParam("id") Long id) {
        wageRuleService.deleteWageRule(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得绩效工资匹配规则")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('mes:wage-rule:query')")
    public CommonResult<WageRuleRespVO> getWageRule(@RequestParam("id") Long id) {
        WageRuleDO wageRule = wageRuleService.getWageRule(id);
        return success(BeanUtils.toBean(wageRule, WageRuleRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得绩效工资匹配规则分页")
    @PreAuthorize("@ss.hasPermission('mes:wage-rule:query')")
    public CommonResult<PageResult<WageRuleRespVO>> getWageRulePage(@Valid WageRulePageReqVO pageReqVO) {
        PageResult<WageRuleDO> pageResult = wageRuleService.getWageRulePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, WageRuleRespVO.class));
    }

    @GetMapping("/active")
    @Operation(summary = "当前执行中的匹配规则")
    @PreAuthorize("@ss.hasPermission('mes:wage-rule:query')")
    public CommonResult<WageRuleRespVO> getActiveRule() {
        WageRuleDO rule = wageRuleService.getActiveRule();
        return success(rule == null ? null : BeanUtils.toBean(rule, WageRuleRespVO.class));
    }

    @GetMapping("/draft")
    @Operation(summary = "当前草稿规则（可编辑）")
    @PreAuthorize("@ss.hasPermission('mes:wage-rule:query')")
    public CommonResult<WageRuleRespVO> getDraftRule() {
        WageRuleDO rule = wageRuleService.getDraftRule();
        return success(rule == null ? null : BeanUtils.toBean(rule, WageRuleRespVO.class));
    }

    @PostMapping("/draft/save")
    @Operation(summary = "保存草稿（无草稿则创建，有则更新）")
    @PreAuthorize("@ss.hasPermission('mes:wage-rule:update')")
    public CommonResult<Long> saveDraftRule(@Valid @RequestBody WageRuleSaveReqVO reqVO) {
        return success(wageRuleService.createOrUpdateDraftRule(reqVO));
    }

    @PutMapping("/activate")
    @Operation(summary = "草稿生效为执行中（维度变更会清空工价配置）")
    @PreAuthorize("@ss.hasPermission('mes:wage-rule:update')")
    public CommonResult<Boolean> activateRule(@RequestParam("id") Long id) {
        wageRuleService.activateRule(id);
        return success(true);
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出绩效工资匹配规则 Excel")
    @PreAuthorize("@ss.hasPermission('mes:wage-rule:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportWageRuleExcel(@Valid WageRulePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<WageRuleDO> list = wageRuleService.getWageRulePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "绩效工资匹配规则.xls", "数据", WageRuleRespVO.class,
                        BeanUtils.toBean(list, WageRuleRespVO.class));
    }

}