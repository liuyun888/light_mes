package cn.c2p.mes.module.mes.controller.admin.operationlog;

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

import cn.c2p.mes.module.mes.controller.admin.operationlog.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.operationlog.OperationLogDO;
import cn.c2p.mes.module.mes.service.operationlog.OperationLogService;

@Tag(name = "管理后台 - 操作日志（工单/任务/报工/库存变更记录）")
@RestController
@RequestMapping("/mes/operation-log")
@Validated
public class OperationLogController {

    @Resource
    private OperationLogService operationLogService;

    @PostMapping("/create")
    @Operation(summary = "创建操作日志（工单/任务/报工/库存变更记录）")
    @PreAuthorize("@ss.hasPermission('mes:operation-log:create')")
    public CommonResult<Long> createOperationLog(@Valid @RequestBody OperationLogSaveReqVO createReqVO) {
        return success(operationLogService.createOperationLog(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新操作日志（工单/任务/报工/库存变更记录）")
    @PreAuthorize("@ss.hasPermission('mes:operation-log:update')")
    public CommonResult<Boolean> updateOperationLog(@Valid @RequestBody OperationLogSaveReqVO updateReqVO) {
        operationLogService.updateOperationLog(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除操作日志（工单/任务/报工/库存变更记录）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:operation-log:delete')")
    public CommonResult<Boolean> deleteOperationLog(@RequestParam("id") Long id) {
        operationLogService.deleteOperationLog(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得操作日志（工单/任务/报工/库存变更记录）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('mes:operation-log:query')")
    public CommonResult<OperationLogRespVO> getOperationLog(@RequestParam("id") Long id) {
        OperationLogDO operationLog = operationLogService.getOperationLog(id);
        return success(BeanUtils.toBean(operationLog, OperationLogRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得操作日志（工单/任务/报工/库存变更记录）分页")
    @PreAuthorize("@ss.hasPermission('mes:operation-log:query')")
    public CommonResult<PageResult<OperationLogRespVO>> getOperationLogPage(@Valid OperationLogPageReqVO pageReqVO) {
        PageResult<OperationLogDO> pageResult = operationLogService.getOperationLogPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, OperationLogRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出操作日志（工单/任务/报工/库存变更记录） Excel")
    @PreAuthorize("@ss.hasPermission('mes:operation-log:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportOperationLogExcel(@Valid OperationLogPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<OperationLogDO> list = operationLogService.getOperationLogPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "操作日志（工单/任务/报工/库存变更记录）.xls", "数据", OperationLogRespVO.class,
                        BeanUtils.toBean(list, OperationLogRespVO.class));
    }

}