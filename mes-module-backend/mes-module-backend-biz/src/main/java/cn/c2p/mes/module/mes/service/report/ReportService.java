package cn.c2p.mes.module.mes.service.report;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.module.mes.controller.admin.report.vo.*;

import java.util.List;

public interface ReportService {

    PageResult<ProductionStatRespVO> getProductionStat(ProductionStatReqVO reqVO);

    PageResult<EmployeePerformanceRespVO> getEmployeePerformance(EmployeePerformanceReqVO reqVO);

    PageResult<WageReportRespVO> getWageReport(WageReportReqVO reqVO);

    List<DefectDistributionRespVO> getDefectDistribution(DefectDistributionReqVO reqVO);

    PageResult<ProductionRecordReportRespVO> getProductionRecord(ProductionRecordReportReqVO reqVO);

    PageResult<WipReportRespVO> getWipReport(WipReportReqVO reqVO);

}
