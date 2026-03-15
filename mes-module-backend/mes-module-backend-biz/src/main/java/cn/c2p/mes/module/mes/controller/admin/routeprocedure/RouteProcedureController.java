package cn.c2p.mes.module.mes.controller.admin.routeprocedure;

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

import cn.c2p.mes.module.mes.controller.admin.routeprocedure.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.routeprocedure.RouteProcedureDO;
import cn.c2p.mes.module.mes.service.routeprocedure.RouteProcedureService;

@Tag(name = "管理后台 - 工艺路线-工序关联（有序）")
@RestController
@RequestMapping("/mes/route-procedure")
@Validated
public class RouteProcedureController {

    @Resource
    private RouteProcedureService routeProcedureService;

    @PostMapping("/create")
    @Operation(summary = "创建工艺路线-工序关联（有序）")
    @PreAuthorize("@ss.hasPermission('mes:route-procedure:create')")
    public CommonResult<Long> createRouteProcedure(@Valid @RequestBody RouteProcedureSaveReqVO createReqVO) {
        return success(routeProcedureService.createRouteProcedure(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新工艺路线-工序关联（有序）")
    @PreAuthorize("@ss.hasPermission('mes:route-procedure:update')")
    public CommonResult<Boolean> updateRouteProcedure(@Valid @RequestBody RouteProcedureSaveReqVO updateReqVO) {
        routeProcedureService.updateRouteProcedure(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除工艺路线-工序关联（有序）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:route-procedure:delete')")
    public CommonResult<Boolean> deleteRouteProcedure(@RequestParam("id") Long id) {
        routeProcedureService.deleteRouteProcedure(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得工艺路线-工序关联（有序）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('mes:route-procedure:query')")
    public CommonResult<RouteProcedureRespVO> getRouteProcedure(@RequestParam("id") Long id) {
        RouteProcedureDO routeProcedure = routeProcedureService.getRouteProcedure(id);
        return success(BeanUtils.toBean(routeProcedure, RouteProcedureRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得工艺路线-工序关联（有序）分页")
    @PreAuthorize("@ss.hasPermission('mes:route-procedure:query')")
    public CommonResult<PageResult<RouteProcedureRespVO>> getRouteProcedurePage(@Valid RouteProcedurePageReqVO pageReqVO) {
        PageResult<RouteProcedureDO> pageResult = routeProcedureService.getRouteProcedurePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, RouteProcedureRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出工艺路线-工序关联（有序） Excel")
    @PreAuthorize("@ss.hasPermission('mes:route-procedure:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportRouteProcedureExcel(@Valid RouteProcedurePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<RouteProcedureDO> list = routeProcedureService.getRouteProcedurePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "工艺路线-工序关联（有序）.xls", "数据", RouteProcedureRespVO.class,
                        BeanUtils.toBean(list, RouteProcedureRespVO.class));
    }

}