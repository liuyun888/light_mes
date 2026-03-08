package cn.c2p.mes.module.backend.controller.admin.commissionflow;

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

import cn.c2p.mes.module.backend.controller.admin.commissionflow.vo.CommissionFlowPageReqVO;
import cn.c2p.mes.module.backend.controller.admin.commissionflow.vo.CommissionFlowRespVO;
import cn.c2p.mes.module.backend.controller.admin.commissionflow.vo.CommissionFlowSaveReqVO;
import cn.c2p.mes.module.backend.controller.admin.commissionflow.vo.CommissionFlowApiLogRespVO;
import cn.c2p.mes.module.backend.controller.admin.commissionflow.vo.CommissionFlowSyncResultRespVO;
import cn.c2p.mes.module.backend.dal.dataobject.commissionflow.CommissionFlowDO;
import cn.c2p.mes.module.backend.service.commissionflow.CommissionFlowService;

@Tag(name = "管理后台 - 轻MES-佣金流水")
@RestController
@RequestMapping("/backend/commission-flow")
@Validated
public class CommissionFlowController {

    @Resource
    private CommissionFlowService commissionFlowService;

    @PostMapping("/create")
    @Operation(summary = "创建轻MES-佣金流水")
    @PreAuthorize("@ss.hasPermission('backend:commission-flow:create')")
    public CommonResult<Long> createCommissionFlow(@Valid @RequestBody CommissionFlowSaveReqVO createReqVO) {
        return success(commissionFlowService.createCommissionFlow(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新轻MES-佣金流水")
    @PreAuthorize("@ss.hasPermission('backend:commission-flow:update')")
    public CommonResult<Boolean> updateCommissionFlow(@Valid @RequestBody CommissionFlowSaveReqVO updateReqVO) {
        commissionFlowService.updateCommissionFlow(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除轻MES-佣金流水")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('backend:commission-flow:delete')")
    public CommonResult<Boolean> deleteCommissionFlow(@RequestParam("id") Long id) {
        commissionFlowService.deleteCommissionFlow(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得轻MES-佣金流水")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('backend:commission-flow:query')")
    public CommonResult<CommissionFlowRespVO> getCommissionFlow(@RequestParam("id") Long id) {
        CommissionFlowDO commissionFlow = commissionFlowService.getCommissionFlow(id);
        CommissionFlowRespVO vo = BeanUtils.toBean(commissionFlow, CommissionFlowRespVO.class);
        if (vo != null && commissionFlow.getAmount() != null) {
            vo.setTaxableAmount(commissionFlow.getAmount());
        }
        return success(vo);
    }

    @GetMapping("/page")
    @Operation(summary = "获得轻MES-佣金流水分页")
    @PreAuthorize("@ss.hasPermission('backend:commission-flow:query')")
    public CommonResult<PageResult<CommissionFlowRespVO>> getCommissionFlowPage(@Valid CommissionFlowPageReqVO pageReqVO) {
        PageResult<CommissionFlowDO> pageResult = commissionFlowService.getCommissionFlowPage(pageReqVO);
        PageResult<CommissionFlowRespVO> voResult = BeanUtils.toBean(pageResult, CommissionFlowRespVO.class);
        for (int i = 0; i < pageResult.getList().size(); i++) {
            CommissionFlowDO d = pageResult.getList().get(i);
            CommissionFlowRespVO v = voResult.getList().get(i);
            if (d.getAmount() != null) {
                v.setTaxableAmount(d.getAmount());
            }
        }
        return success(voResult);
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出轻MES-佣金流水 Excel")
    @PreAuthorize("@ss.hasPermission('backend:commission-flow:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportCommissionFlowExcel(@Valid CommissionFlowPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CommissionFlowDO> list = commissionFlowService.getCommissionFlowPage(pageReqVO).getList();
        List<CommissionFlowRespVO> voList = BeanUtils.toBean(list, CommissionFlowRespVO.class);
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getAmount() != null) {
                voList.get(i).setTaxableAmount(list.get(i).getAmount());
            }
        }
        ExcelUtils.write(response, "轻MES-佣金流水.xls", "数据", CommissionFlowRespVO.class, voList);
    }

    @PostMapping("/sync-insurance")
    @Operation(summary = "同步佣金流水到保服")
    @Parameter(name = "id", description = "佣金流水ID", required = true)
    @PreAuthorize("@ss.hasPermission('backend:commission-flow:update')")
    public CommonResult<Boolean> syncToInsurance(@RequestParam("id") Long id) {
        commissionFlowService.syncToInsurance(id);
        return success(true);
    }

    @GetMapping("/query-payment-status")
    @Operation(summary = "查询并更新佣金流水支付状态")
    @Parameter(name = "id", description = "佣金流水ID", required = true)
    @PreAuthorize("@ss.hasPermission('backend:commission-flow:query')")
    public CommonResult<Boolean> queryPaymentStatus(@RequestParam("id") Long id) {
        commissionFlowService.queryPaymentStatus(id);
        return success(true);
    }

    @GetMapping("/sync-result")
    @Operation(summary = "获取同步保服的返回信息和结果")
    @Parameter(name = "id", description = "佣金流水ID", required = true)
    @PreAuthorize("@ss.hasPermission('backend:commission-flow:query')")
    public CommonResult<CommissionFlowSyncResultRespVO> getSyncResult(@RequestParam("id") Long id) {
        return success(commissionFlowService.getSyncResult(id));
    }

    @GetMapping("/api-logs")
    @Operation(summary = "获取佣金流水与保服接口交互的 API 调用日志")
    @Parameter(name = "id", description = "佣金流水ID", required = true)
    @PreAuthorize("@ss.hasPermission('backend:commission-flow:query')")
    public CommonResult<List<CommissionFlowApiLogRespVO>> getApiLogs(@RequestParam("id") Long id) {
        return success(commissionFlowService.getApiLogs(id));
    }

}