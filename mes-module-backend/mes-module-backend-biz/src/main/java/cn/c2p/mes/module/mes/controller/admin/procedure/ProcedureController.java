package cn.c2p.mes.module.mes.controller.admin.procedure;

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

import cn.c2p.mes.module.mes.controller.admin.procedure.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.procedure.ProcedureDO;
import cn.c2p.mes.module.mes.service.procedure.ProcedureService;

@Tag(name = "管理后台 - 工序定义")
@RestController
@RequestMapping("/mes/procedure")
@Validated
public class ProcedureController {

    @Resource
    private ProcedureService procedureService;

    @PostMapping("/create")
    @Operation(summary = "创建工序定义")
    @PreAuthorize("@ss.hasPermission('mes:procedure:create')")
    public CommonResult<Long> createProcedure(@Valid @RequestBody ProcedureSaveReqVO createReqVO) {
        return success(procedureService.createProcedure(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新工序定义")
    @PreAuthorize("@ss.hasPermission('mes:procedure:update')")
    public CommonResult<Boolean> updateProcedure(@Valid @RequestBody ProcedureSaveReqVO updateReqVO) {
        procedureService.updateProcedure(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除工序定义")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:procedure:delete')")
    public CommonResult<Boolean> deleteProcedure(@RequestParam("id") Long id) {
        procedureService.deleteProcedure(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得工序定义")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('mes:procedure:query')")
    public CommonResult<ProcedureRespVO> getProcedure(@RequestParam("id") Long id) {
        ProcedureDO procedure = procedureService.getProcedure(id);
        return success(BeanUtils.toBean(procedure, ProcedureRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得工序定义分页")
    @PreAuthorize("@ss.hasPermission('mes:procedure:query')")
    public CommonResult<PageResult<ProcedureRespVO>> getProcedurePage(@Valid ProcedurePageReqVO pageReqVO) {
        PageResult<ProcedureDO> pageResult = procedureService.getProcedurePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ProcedureRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出工序定义 Excel")
    @PreAuthorize("@ss.hasPermission('mes:procedure:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportProcedureExcel(@Valid ProcedurePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ProcedureDO> list = procedureService.getProcedurePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "工序定义.xls", "数据", ProcedureRespVO.class,
                        BeanUtils.toBean(list, ProcedureRespVO.class));
    }

}