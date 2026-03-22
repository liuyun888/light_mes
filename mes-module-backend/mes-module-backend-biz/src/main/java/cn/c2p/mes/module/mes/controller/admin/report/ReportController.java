package cn.c2p.mes.module.mes.controller.admin.report;

import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.module.mes.controller.admin.report.vo.*;
import cn.c2p.mes.module.mes.service.report.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 统计报表")
@RestController
@RequestMapping("/mes/report")
@Validated
public class ReportController {

    @Resource
    private ReportService reportService;

    @GetMapping("/production-stat/page")
    @Operation(summary = "产量统计")
    @PreAuthorize("@ss.hasPermission('mes:record:query')")
    public CommonResult<PageResult<ProductionStatRespVO>> productionStat(@Valid ProductionStatReqVO reqVO) {
        return success(reportService.getProductionStat(reqVO));
    }

    @GetMapping("/employee-performance/page")
    @Operation(summary = "员工绩效")
    @PreAuthorize("@ss.hasPermission('mes:record:query')")
    public CommonResult<PageResult<EmployeePerformanceRespVO>> employeePerformance(@Valid EmployeePerformanceReqVO reqVO) {
        return success(reportService.getEmployeePerformance(reqVO));
    }

    @GetMapping("/wage/page")
    @Operation(summary = "工资报表")
    @PreAuthorize("@ss.hasPermission('mes:record:query')")
    public CommonResult<PageResult<WageReportRespVO>> wageReport(@Valid WageReportReqVO reqVO) {
        return success(reportService.getWageReport(reqVO));
    }

    @GetMapping("/defect-distribution")
    @Operation(summary = "不良品分布（按周期汇总，MVP 不按不良项拆解）")
    @PreAuthorize("@ss.hasPermission('mes:record:query')")
    public CommonResult<List<DefectDistributionRespVO>> defectDistribution(@Valid DefectDistributionReqVO reqVO) {
        return success(reportService.getDefectDistribution(reqVO));
    }

    @GetMapping("/production-record/page")
    @Operation(summary = "生产报表（报工明细）")
    @PreAuthorize("@ss.hasPermission('mes:record:query')")
    public CommonResult<PageResult<ProductionRecordReportRespVO>> productionRecord(@Valid ProductionRecordReportReqVO reqVO) {
        return success(reportService.getProductionRecord(reqVO));
    }

    @GetMapping("/wip/page")
    @Operation(summary = "在制品报表（工单+工序嵌套）")
    @PreAuthorize("@ss.hasPermission('mes:record:query')")
    public CommonResult<PageResult<WipReportRespVO>> wipReport(@Valid WipReportReqVO reqVO) {
        return success(reportService.getWipReport(reqVO));
    }

}
