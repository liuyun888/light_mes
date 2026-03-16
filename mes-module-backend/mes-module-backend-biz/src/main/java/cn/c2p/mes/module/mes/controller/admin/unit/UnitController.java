package cn.c2p.mes.module.mes.controller.admin.unit;

import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import java.io.IOException;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

import cn.c2p.mes.framework.excel.core.util.ExcelUtils;

import cn.c2p.mes.framework.apilog.core.annotation.ApiAccessLog;
import static cn.c2p.mes.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.c2p.mes.module.mes.controller.admin.unit.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.unit.UnitDO;
import cn.c2p.mes.module.mes.service.unit.UnitService;

@Tag(name = "管理后台 - 计量单位")
@RestController
@RequestMapping("/mes/unit")
@Validated
public class UnitController {

    @Resource
    private UnitService unitService;

    @PostMapping("/create")
    @Operation(summary = "创建计量单位")
    @PreAuthorize("@ss.hasPermission('mes:unit:create')")
    public CommonResult<Long> createUnit(@Valid @RequestBody UnitSaveReqVO createReqVO) {
        return success(unitService.createUnit(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新计量单位")
    @PreAuthorize("@ss.hasPermission('mes:unit:update')")
    public CommonResult<Boolean> updateUnit(@Valid @RequestBody UnitSaveReqVO updateReqVO) {
        unitService.updateUnit(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除计量单位")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:unit:delete')")
    public CommonResult<Boolean> deleteUnit(@RequestParam("id") Long id) {
        unitService.deleteUnit(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得计量单位")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('mes:unit:query')")
    public CommonResult<UnitRespVO> getUnit(@RequestParam("id") Long id) {
        UnitDO unit = unitService.getUnit(id);
        return success(BeanUtils.toBean(unit, UnitRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得计量单位分页")
    @PreAuthorize("@ss.hasPermission('mes:unit:query')")
    public CommonResult<PageResult<UnitRespVO>> getUnitPage(@Valid UnitPageReqVO pageReqVO) {
        PageResult<UnitDO> pageResult = unitService.getUnitPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, UnitRespVO.class));
    }

    @GetMapping("/list-all-simple")
    @Operation(summary = "获得全部计量单位列表（下拉）")
    @PreAuthorize("@ss.hasPermission('mes:unit:query')")
    public CommonResult<List<UnitRespVO>> getUnitList() {
        List<UnitDO> list = unitService.getUnitList();
        return success(BeanUtils.toBean(list, UnitRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出计量单位 Excel")
    @PreAuthorize("@ss.hasPermission('mes:unit:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportUnitExcel(@Valid UnitPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(cn.c2p.mes.framework.common.pojo.PageParam.PAGE_SIZE_NONE);
        List<UnitDO> list = unitService.getUnitPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "计量单位.xls", "数据", UnitRespVO.class,
                        BeanUtils.toBean(list, UnitRespVO.class));
    }

}