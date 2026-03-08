package cn.c2p.mes.module.backend.controller.admin.workcontract;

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

import cn.c2p.mes.module.backend.controller.admin.workcontract.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.workcontract.WorkContractDO;
import cn.c2p.mes.module.backend.service.workcontract.WorkContractService;

@Tag(name = "管理后台 - 轻MES-电子合同")
@RestController
@RequestMapping("/backend/work-contract")
@Validated
public class WorkContractController {

    @Resource
    private WorkContractService workContractService;

    @PostMapping("/create")
    @Operation(summary = "创建轻MES-电子合同")
    @PreAuthorize("@ss.hasPermission('backend:work-contract:create')")
    public CommonResult<Long> createWorkContract(@Valid @RequestBody WorkContractSaveReqVO createReqVO) {
        return success(workContractService.createWorkContract(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新轻MES-电子合同")
    @PreAuthorize("@ss.hasPermission('backend:work-contract:update')")
    public CommonResult<Boolean> updateWorkContract(@Valid @RequestBody WorkContractSaveReqVO updateReqVO) {
        workContractService.updateWorkContract(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除轻MES-电子合同")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('backend:work-contract:delete')")
    public CommonResult<Boolean> deleteWorkContract(@RequestParam("id") Long id) {
        workContractService.deleteWorkContract(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得轻MES-电子合同")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('backend:work-contract:query')")
    public CommonResult<WorkContractRespVO> getWorkContract(@RequestParam("id") Long id) {
        WorkContractDO workContract = workContractService.getWorkContract(id);
        return success(BeanUtils.toBean(workContract, WorkContractRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得轻MES-电子合同分页")
    @PreAuthorize("@ss.hasPermission('backend:work-contract:query')")
    public CommonResult<PageResult<WorkContractRespVO>> getWorkContractPage(@Valid WorkContractPageReqVO pageReqVO) {
        PageResult<WorkContractDO> pageResult = workContractService.getWorkContractPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, WorkContractRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出轻MES-电子合同 Excel")
    @PreAuthorize("@ss.hasPermission('backend:work-contract:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportWorkContractExcel(@Valid WorkContractPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<WorkContractDO> list = workContractService.getWorkContractPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "轻MES-电子合同.xls", "数据", WorkContractRespVO.class,
                        BeanUtils.toBean(list, WorkContractRespVO.class));
    }

}