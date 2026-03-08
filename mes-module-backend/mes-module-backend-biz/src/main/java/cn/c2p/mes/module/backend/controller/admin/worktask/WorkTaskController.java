package cn.c2p.mes.module.backend.controller.admin.worktask;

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

import cn.c2p.mes.module.backend.controller.admin.worktask.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.worktask.WorkTaskDO;
import cn.c2p.mes.module.backend.service.worktask.WorkTaskService;

@Tag(name = "管理后台 - 轻MES-任务")
@RestController
@RequestMapping("/backend/work-task")
@Validated
public class WorkTaskController {

    @Resource
    private WorkTaskService workTaskService;

    @PostMapping("/create")
    @Operation(summary = "创建轻MES-任务")
    @PreAuthorize("@ss.hasPermission('backend:work-task:create')")
    public CommonResult<Long> createWorkTask(@Valid @RequestBody WorkTaskSaveReqVO createReqVO) {
        return success(workTaskService.createWorkTask(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新轻MES-任务")
    @PreAuthorize("@ss.hasPermission('backend:work-task:update')")
    public CommonResult<Boolean> updateWorkTask(@Valid @RequestBody WorkTaskSaveReqVO updateReqVO) {
        workTaskService.updateWorkTask(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除轻MES-任务")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('backend:work-task:delete')")
    public CommonResult<Boolean> deleteWorkTask(@RequestParam("id") Long id) {
        workTaskService.deleteWorkTask(id);
        return success(true);
    }

    @PutMapping("/audit")
    @Operation(summary = "审核任务（仅草稿可审核：审核通过=已发布，已关闭）")
    @PreAuthorize("@ss.hasPermission('backend:work-task:update')")
    public CommonResult<Boolean> auditWorkTask(@Valid @RequestBody WorkTaskAuditReqVO reqVO) {
        workTaskService.auditWorkTask(reqVO.getId(), reqVO.getStatus());
        return success(true);
    }

    @PutMapping("/batch-status")
    @Operation(summary = "批量更新任务状态（批量结束/批量关闭）")
    @PreAuthorize("@ss.hasPermission('backend:work-task:update')")
    public CommonResult<Boolean> batchUpdateStatus(@Valid @RequestBody WorkTaskBatchStatusReqVO reqVO) {
        workTaskService.batchUpdateStatus(reqVO.getIds(), reqVO.getStatus());
        return success(true);
    }

    @PutMapping("/batch-audit")
    @Operation(summary = "批量审核任务（仅草稿可审核：1-审核通过 3-审核不通过/已关闭）")
    @PreAuthorize("@ss.hasPermission('backend:work-task:update')")
    public CommonResult<Boolean> batchAudit(@Valid @RequestBody WorkTaskBatchStatusReqVO reqVO) {
        workTaskService.batchAudit(reqVO.getIds(), reqVO.getStatus());
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得轻MES-任务")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('backend:work-task:query')")
    public CommonResult<WorkTaskRespVO> getWorkTask(@RequestParam("id") Long id) {
        WorkTaskDO workTask = workTaskService.getWorkTask(id);
        return success(BeanUtils.toBean(workTask, WorkTaskRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得轻MES-任务分页")
    @PreAuthorize("@ss.hasPermission('backend:work-task:query')")
    public CommonResult<PageResult<WorkTaskRespVO>> getWorkTaskPage(@Valid WorkTaskPageReqVO pageReqVO) {
        return success(workTaskService.getWorkTaskPageWithReceivedNum(pageReqVO));
    }

    @GetMapping("/receivers")
    @Operation(summary = "获取任务领取人列表")
    @Parameter(name = "taskId", description = "任务ID", required = true)
    @PreAuthorize("@ss.hasPermission('backend:work-task:query')")
    public CommonResult<List<TaskReceiverRespVO>> getTaskReceivers(@RequestParam("taskId") Long taskId) {
        return success(workTaskService.getTaskReceivers(taskId));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出轻MES-任务 Excel")
    @PreAuthorize("@ss.hasPermission('backend:work-task:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportWorkTaskExcel(@Valid WorkTaskPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<WorkTaskRespVO> list = workTaskService.getWorkTaskPageWithReceivedNum(pageReqVO).getList();
        ExcelUtils.write(response, "轻MES-任务.xls", "数据", WorkTaskRespVO.class, list);
    }

}