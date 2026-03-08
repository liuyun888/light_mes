package cn.c2p.mes.module.backend.controller.admin.workorder;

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

import cn.c2p.mes.module.backend.controller.admin.workorder.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.workorder.WorkOrderDO;
import cn.c2p.mes.module.backend.dal.dataobject.userinfo.UserInfoDO;
import cn.c2p.mes.module.backend.dal.mysql.userinfo.UserInfoMapper;
import cn.c2p.mes.module.backend.service.workorder.WorkOrderService;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Tag(name = "管理后台 - 轻MES-任务订单")
@RestController
@RequestMapping("/backend/work-order")
@Validated
public class WorkOrderController {

    @Resource
    private WorkOrderService workOrderService;

    @Resource
    private UserInfoMapper userInfoMapper;

    @PostMapping("/create")
    @Operation(summary = "创建轻MES-任务订单")
    @PreAuthorize("@ss.hasPermission('backend:work-order:create')")
    public CommonResult<Long> createWorkOrder(@Valid @RequestBody WorkOrderSaveReqVO createReqVO) {
        return success(workOrderService.createWorkOrder(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新轻MES-任务订单")
    @PreAuthorize("@ss.hasPermission('backend:work-order:update')")
    public CommonResult<Boolean> updateWorkOrder(@Valid @RequestBody WorkOrderSaveReqVO updateReqVO) {
        workOrderService.updateWorkOrder(updateReqVO);
        return success(true);
    }

    @PostMapping("/confirm")
    @Operation(summary = "确认工单（完成/未完成）")
    @PreAuthorize("@ss.hasPermission('backend:work-order:update')")
    public CommonResult<Boolean> confirmWorkOrder(@Valid @RequestBody WorkOrderConfirmReqVO reqVO) {
        if (reqVO.getId() != null) {
            workOrderService.confirmWorkOrder(reqVO.getId(), reqVO.getCompleted(), reqVO.getAuditReason());
        } else if (reqVO.getIds() != null && !reqVO.getIds().isEmpty()) {
            workOrderService.confirmWorkOrderBatch(reqVO.getIds(), reqVO.getCompleted(), reqVO.getAuditReason());
        }
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除轻MES-任务订单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('backend:work-order:delete')")
    public CommonResult<Boolean> deleteWorkOrder(@RequestParam("id") Long id) {
        workOrderService.deleteWorkOrder(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得轻MES-任务订单")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('backend:work-order:query')")
    public CommonResult<WorkOrderRespVO> getWorkOrder(@RequestParam("id") Long id) {
        WorkOrderDO workOrder = workOrderService.getWorkOrder(id);
        return success(BeanUtils.toBean(workOrder, WorkOrderRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得轻MES-任务订单分页")
    @PreAuthorize("@ss.hasPermission('backend:work-order:query')")
    public CommonResult<PageResult<WorkOrderRespVO>> getWorkOrderPage(@Valid WorkOrderPageReqVO pageReqVO) {
        PageResult<WorkOrderDO> pageResult = workOrderService.getWorkOrderPage(pageReqVO);
        List<WorkOrderRespVO> list = BeanUtils.toBean(pageResult.getList(), WorkOrderRespVO.class);
        if (!list.isEmpty()) {
            List<Long> userIds = list.stream().map(WorkOrderRespVO::getUserId).distinct().collect(Collectors.toList());
            List<UserInfoDO> users = userInfoMapper.selectBatchIds(userIds);
            Map<Long, String> userNameMap = users.stream().collect(Collectors.toMap(UserInfoDO::getId,
                    u -> StringUtils.hasText(u.getRealName()) ? u.getRealName() : (u.getNickname() != null ? u.getNickname() : "")));
            list.forEach(vo -> vo.setUserName(userNameMap.getOrDefault(vo.getUserId(), "")));
        }
        return success(new PageResult<>(list, pageResult.getTotal()));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出轻MES-任务订单 Excel")
    @PreAuthorize("@ss.hasPermission('backend:work-order:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportWorkOrderExcel(@Valid WorkOrderPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<WorkOrderDO> list = workOrderService.getWorkOrderPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "轻MES-任务订单.xls", "数据", WorkOrderRespVO.class,
                        BeanUtils.toBean(list, WorkOrderRespVO.class));
    }

}