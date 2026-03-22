package cn.c2p.mes.module.mes.service.report;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.module.mes.controller.admin.report.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.statistics.*;
import cn.c2p.mes.module.mes.dal.dataobject.task.TaskDO;
import cn.c2p.mes.module.mes.dal.dataobject.workorder.WorkOrderDO;
import cn.c2p.mes.module.mes.dal.mysql.report.ReportMapper;
import cn.c2p.mes.module.mes.dal.mysql.task.TaskMapper;
import cn.c2p.mes.module.mes.dal.mysql.workorder.WorkOrderMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportServiceImpl implements ReportService {

    @Resource
    private ReportMapper reportMapper;
    @Resource
    private WorkOrderMapper workOrderMapper;
    @Resource
    private TaskMapper taskMapper;

    @Override
    public PageResult<ProductionStatRespVO> getProductionStat(ProductionStatReqVO reqVO) {
        Page<ProductionStatRow> page = new Page<>(reqVO.getPageNo(), reqVO.getPageSize());
        IPage<ProductionStatRow> result = reportMapper.selectProductionStat(page, reqVO);
        return new PageResult<>(BeanUtils.toBean(result.getRecords(), ProductionStatRespVO.class), result.getTotal());
    }

    @Override
    public PageResult<EmployeePerformanceRespVO> getEmployeePerformance(EmployeePerformanceReqVO reqVO) {
        Page<EmployeePerformanceRow> page = new Page<>(reqVO.getPageNo(), reqVO.getPageSize());
        IPage<EmployeePerformanceRow> result = reportMapper.selectEmployeePerformance(page, reqVO);
        return new PageResult<>(BeanUtils.toBean(result.getRecords(), EmployeePerformanceRespVO.class), result.getTotal());
    }

    @Override
    public PageResult<WageReportRespVO> getWageReport(WageReportReqVO reqVO) {
        Page<WageReportRow> page = new Page<>(reqVO.getPageNo(), reqVO.getPageSize());
        IPage<WageReportRow> result = reportMapper.selectWageReport(page, reqVO);
        return new PageResult<>(BeanUtils.toBean(result.getRecords(), WageReportRespVO.class), result.getTotal());
    }

    @Override
    public List<DefectDistributionRespVO> getDefectDistribution(DefectDistributionReqVO reqVO) {
        List<DefectDistributionRow> rows = reportMapper.selectDefectDistribution(reqVO);
        BigDecimal sum = rows.stream()
                .map(r -> r.getTotalDefectQty() == null ? BigDecimal.ZERO : r.getTotalDefectQty())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        List<DefectDistributionRespVO> list = new ArrayList<>();
        for (DefectDistributionRow row : rows) {
            DefectDistributionRespVO vo = new DefectDistributionRespVO();
            vo.setPeriod(row.getPeriod());
            vo.setTotalDefectQty(row.getTotalDefectQty());
            if (sum.compareTo(BigDecimal.ZERO) > 0 && row.getTotalDefectQty() != null) {
                vo.setPercentage(row.getTotalDefectQty().multiply(BigDecimal.valueOf(100))
                        .divide(sum, 2, RoundingMode.HALF_UP));
            } else {
                vo.setPercentage(BigDecimal.ZERO);
            }
            list.add(vo);
        }
        return list;
    }

    @Override
    public PageResult<ProductionRecordReportRespVO> getProductionRecord(ProductionRecordReportReqVO reqVO) {
        Page<ProductionRecordRow> page = new Page<>(reqVO.getPageNo(), reqVO.getPageSize());
        IPage<ProductionRecordRow> result = reportMapper.selectProductionRecord(page, reqVO);
        return new PageResult<>(BeanUtils.toBean(result.getRecords(), ProductionRecordReportRespVO.class), result.getTotal());
    }

    @Override
    public PageResult<WipReportRespVO> getWipReport(WipReportReqVO reqVO) {
        LambdaQueryWrapperX<WorkOrderDO> w = new LambdaQueryWrapperX<>();
        w.likeIfPresent(WorkOrderDO::getOrderNo, reqVO.getWorkOrderNo());
        w.likeIfPresent(WorkOrderDO::getProductCode, reqVO.getProductCode());
        w.likeIfPresent(WorkOrderDO::getProductName, reqVO.getProductName());
        w.eqIfPresent(WorkOrderDO::getStatus, reqVO.getWorkOrderStatus());
        w.betweenIfPresent(WorkOrderDO::getPlanStart, reqVO.getPlanStart());
        w.betweenIfPresent(WorkOrderDO::getPlanEnd, reqVO.getPlanEnd());
        w.orderByDesc(WorkOrderDO::getId);
        PageResult<WorkOrderDO> pr = workOrderMapper.selectPage(reqVO, w);
        List<Long> ids = pr.getList().stream().map(WorkOrderDO::getId).toList();
        if (ids.isEmpty()) {
            return new PageResult<>(List.of(), pr.getTotal());
        }
        List<TaskDO> allTasks = taskMapper.selectList(new LambdaQueryWrapperX<TaskDO>()
                .in(TaskDO::getWorkOrderId, ids)
                .orderByAsc(TaskDO::getWorkOrderId)
                .orderByAsc(TaskDO::getSeq));
        Map<Long, List<TaskDO>> byOrder = allTasks.stream().collect(Collectors.groupingBy(TaskDO::getWorkOrderId));
        List<WipReportRespVO> vos = new ArrayList<>();
        for (WorkOrderDO o : pr.getList()) {
            WipReportRespVO v = new WipReportRespVO();
            v.setWorkOrderId(o.getId());
            v.setOrderNo(o.getOrderNo());
            v.setProductName(o.getProductName());
            v.setProductCode(o.getProductCode());
            v.setPlanQty(o.getPlanQty());
            v.setGoodQty(o.getGoodQty());
            v.setDefectQty(o.getDefectQty());
            v.setPlanStart(o.getPlanStart());
            v.setPlanEnd(o.getPlanEnd());
            v.setActualStart(o.getActualStart());
            v.setActualEnd(o.getActualEnd());
            v.setStatus(o.getStatus());
            List<TaskDO> ts = byOrder.getOrDefault(o.getId(), List.of());
            List<WipTaskVO> tvs = new ArrayList<>();
            for (TaskDO t : ts) {
                WipTaskVO tv = new WipTaskVO();
                tv.setTaskId(t.getId());
                tv.setSeq(t.getSeq());
                tv.setProcedureName(t.getProcedureName());
                tv.setStatus(t.getStatus());
                tv.setPlanQty(t.getPlanQty());
                tv.setGoodQty(t.getGoodQty());
                tv.setDefectQty(t.getDefectQty());
                tvs.add(tv);
            }
            v.setTasks(tvs);
            vos.add(v);
        }
        return new PageResult<>(vos, pr.getTotal());
    }

}
