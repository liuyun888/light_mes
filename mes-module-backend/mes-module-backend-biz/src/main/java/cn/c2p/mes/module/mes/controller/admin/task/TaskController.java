package cn.c2p.mes.module.mes.controller.admin.task;

import cn.c2p.mes.framework.apilog.core.annotation.ApiAccessLog;
import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.excel.core.util.ExcelUtils;
import cn.c2p.mes.module.mes.controller.admin.task.vo.*;
import cn.c2p.mes.module.mes.service.task.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

import static cn.c2p.mes.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 工序任务（工单下每道工序对应一条记录）")
@RestController
@RequestMapping("/mes/task")
@Validated
public class TaskController {

    @Resource
    private TaskService taskService;

    @PostMapping("/create")
    @Operation(summary = "创建工序任务（工单下每道工序对应一条记录）")
    @PreAuthorize("@ss.hasPermission('mes:task:create')")
    public CommonResult<Long> createTask(@Valid @RequestBody TaskSaveReqVO createReqVO) {
        return success(taskService.createTask(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新工序任务（全量字段）")
    @PreAuthorize("@ss.hasPermission('mes:task:update')")
    public CommonResult<Boolean> updateTask(@Valid @RequestBody TaskSaveReqVO updateReqVO) {
        taskService.updateTask(updateReqVO);
        return success(true);
    }

    @PutMapping("/update-partial")
    @Operation(summary = "编辑任务（配比/计划数/计划时间）")
    @PreAuthorize("@ss.hasPermission('mes:task:update')")
    public CommonResult<Boolean> updateTaskPartial(@Valid @RequestBody TaskUpdateReqVO updateReqVO) {
        taskService.updateTask(updateReqVO);
        return success(true);
    }

    @PostMapping("/assign")
    @Operation(summary = "分配任务（覆盖被指派人）")
    @PreAuthorize("@ss.hasPermission('mes:task:update')")
    public CommonResult<Boolean> assignTask(@Valid @RequestBody TaskAssignReqVO reqVO) {
        taskService.assignTask(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除工序任务（工单下每道工序对应一条记录）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:task:delete')")
    public CommonResult<Boolean> deleteTask(@RequestParam("id") Long id) {
        taskService.deleteTask(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得工序任务（含报工条数等）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('mes:task:query')")
    public CommonResult<TaskDetailRespVO> getTask(@RequestParam("id") Long id) {
        return success(taskService.getTaskDetail(id));
    }

    @GetMapping("/detail")
    @Operation(summary = "任务详情（同 get，便于前端语义化）")
    @PreAuthorize("@ss.hasPermission('mes:task:query')")
    public CommonResult<TaskDetailRespVO> getTaskDetail(@RequestParam("id") Long id) {
        return success(taskService.getTaskDetail(id));
    }

    @GetMapping("/list-by-work-order")
    @Operation(summary = "按工单查询任务列表")
    @PreAuthorize("@ss.hasPermission('mes:task:query')")
    public CommonResult<List<TaskRespVO>> listByWorkOrder(@RequestParam("workOrderId") Long workOrderId) {
        return success(taskService.getTasksByWorkOrder(workOrderId));
    }

    @GetMapping("/page")
    @Operation(summary = "获得工序任务分页（含工单号/产品/被指派人等）")
    @PreAuthorize("@ss.hasPermission('mes:task:query')")
    public CommonResult<PageResult<TaskRespVO>> getTaskPage(@Valid TaskPageReqVO pageReqVO) {
        return success(taskService.getTaskPage(pageReqVO));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出工序任务 Excel")
    @PreAuthorize("@ss.hasPermission('mes:task:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportTaskExcel(@Valid TaskPageReqVO pageReqVO,
                                HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<TaskRespVO> list = taskService.getTaskPage(pageReqVO).getList();
        ExcelUtils.write(response, "工序任务.xls", "数据", TaskRespVO.class, list);
    }

}
