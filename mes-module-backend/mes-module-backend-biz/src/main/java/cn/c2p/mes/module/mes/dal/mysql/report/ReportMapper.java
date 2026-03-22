package cn.c2p.mes.module.mes.dal.mysql.report;

import cn.c2p.mes.module.mes.controller.admin.report.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.statistics.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ReportMapper {

    IPage<ProductionStatRow> selectProductionStat(IPage<?> page, @Param("req") ProductionStatReqVO req);

    IPage<EmployeePerformanceRow> selectEmployeePerformance(IPage<?> page, @Param("req") EmployeePerformanceReqVO req);

    IPage<ProductionRecordRow> selectProductionRecord(IPage<?> page, @Param("req") ProductionRecordReportReqVO req);

    List<DefectDistributionRow> selectDefectDistribution(@Param("req") DefectDistributionReqVO req);

    IPage<WageReportRow> selectWageReport(IPage<?> page, @Param("req") WageReportReqVO req);

}
