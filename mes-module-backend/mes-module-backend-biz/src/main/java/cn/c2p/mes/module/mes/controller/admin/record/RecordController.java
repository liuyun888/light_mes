package cn.c2p.mes.module.mes.controller.admin.record;

import cn.c2p.mes.framework.apilog.core.annotation.ApiAccessLog;
import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.excel.core.util.ExcelUtils;
import cn.c2p.mes.module.mes.controller.admin.record.vo.*;
import cn.c2p.mes.module.mes.service.record.RecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

import static cn.c2p.mes.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 报工记录")
@RestController
@RequestMapping("/mes/record")
@Validated
public class RecordController {

    @Autowired
    private RecordService recordService;

    @PostMapping("/create")
    @Operation(summary = "创建报工")
    @PreAuthorize("@ss.hasPermission('mes:record:create')")
    public CommonResult<Long> createRecord(@Valid @RequestBody RecordSaveReqVO createReqVO) {
        return success(recordService.createRecord(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "编辑报工（待审批；工单/工序不可改）")
    @PreAuthorize("@ss.hasPermission('mes:record:update')")
    public CommonResult<Boolean> updateRecord(@Valid @RequestBody RecordSaveReqVO updateReqVO) {
        recordService.updateRecord(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除报工")
    @PreAuthorize("@ss.hasPermission('mes:record:delete')")
    public CommonResult<Boolean> deleteRecord(@RequestParam("id") Long id) {
        recordService.deleteRecord(id);
        return success(true);
    }

    @PostMapping("/approve")
    @Operation(summary = "审批通过")
    @PreAuthorize("@ss.hasPermission('mes:record:approve')")
    public CommonResult<Boolean> approve(@Valid @RequestBody RecordApproveReqVO reqVO) {
        recordService.approveRecord(reqVO.getId(), reqVO.getRemark());
        return success(true);
    }

    @PostMapping("/reject")
    @Operation(summary = "驳回")
    @PreAuthorize("@ss.hasPermission('mes:record:approve')")
    public CommonResult<Boolean> reject(@Valid @RequestBody RecordRejectReqVO reqVO) {
        recordService.rejectRecord(reqVO.getId(), reqVO.getRemark());
        return success(true);
    }

    @PostMapping("/cancel-approve")
    @Operation(summary = "取消审批")
    @PreAuthorize("@ss.hasPermission('mes:record:approve')")
    public CommonResult<Boolean> cancelApprove(@RequestParam("id") Long id) {
        recordService.cancelApproveRecord(id);
        return success(true);
    }

    @PostMapping("/batch-approve")
    @Operation(summary = "批量审批通过")
    @PreAuthorize("@ss.hasPermission('mes:record:approve')")
    public CommonResult<RecordBatchApproveResultVO> batchApprove(@Valid @RequestBody RecordBatchApproveReqVO reqVO) {
        return success(recordService.batchApproveRecord(reqVO.getIds()));
    }

    @PostMapping("/wage-preview")
    @Operation(summary = "工资预览")
    @PreAuthorize("@ss.hasPermission('mes:record:query')")
    public CommonResult<BigDecimal> wagePreview(@Valid @RequestBody RecordSaveReqVO previewReqVO) {
        return success(recordService.calculateWagePreview(previewReqVO));
    }

    @GetMapping("/get")
    @Operation(summary = "报工详情")
    @PreAuthorize("@ss.hasPermission('mes:record:query')")
    public CommonResult<RecordDetailRespVO> getRecord(@RequestParam("id") Long id) {
        return success(recordService.getRecordDetail(id));
    }

    @GetMapping("/detail")
    @Operation(summary = "报工详情（同 get）")
    @PreAuthorize("@ss.hasPermission('mes:record:query')")
    public CommonResult<RecordDetailRespVO> getDetail(@RequestParam("id") Long id) {
        return success(recordService.getRecordDetail(id));
    }

    @GetMapping("/page")
    @Operation(summary = "报工分页")
    @PreAuthorize("@ss.hasPermission('mes:record:query')")
    public CommonResult<PageResult<RecordRespVO>> getRecordPage(@Valid RecordPageReqVO pageReqVO) {
        return success(recordService.getRecordPage(pageReqVO));
    }

    @PostMapping("/import")
    @Operation(summary = "批量导入报工（已审批）")
    @PreAuthorize("@ss.hasPermission('mes:record:create')")
    public CommonResult<RecordImportResultVO> batchImport(@Valid @RequestBody List<RecordImportRowVO> rows) {
        return success(recordService.batchImportRecord(rows));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出报工 Excel")
    @PreAuthorize("@ss.hasPermission('mes:record:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportRecordExcel(@Valid RecordPageReqVO pageReqVO, HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<RecordRespVO> list = recordService.exportRecord(pageReqVO);
        ExcelUtils.write(response, "报工记录.xls", "数据", RecordRespVO.class, list);
    }
}
