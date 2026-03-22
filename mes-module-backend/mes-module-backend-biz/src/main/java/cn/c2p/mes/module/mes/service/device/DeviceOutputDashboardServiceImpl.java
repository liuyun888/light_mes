package cn.c2p.mes.module.mes.service.device;

import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.module.mes.controller.admin.device.vo.DeviceOutputBoardRespVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.dashboard.DeviceDailyTrendPointVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.dashboard.DeviceHourlyTrendRespVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.dashboard.DeviceOutputProcedureBoardRespVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.dashboard.DeviceRealtimeShiftRespVO;
import cn.c2p.mes.module.mes.dal.dataobject.device.MesDeviceDO;
import cn.c2p.mes.module.mes.dal.dataobject.device.MesDeviceOutputDailyDO;
import cn.c2p.mes.module.mes.dal.dataobject.device.MesDeviceShiftConfigDO;
import cn.c2p.mes.module.mes.dal.mysql.device.MesDeviceMapper;
import cn.c2p.mes.module.mes.dal.mysql.device.MesDeviceOutputDailyMapper;
import cn.c2p.mes.module.mes.dal.mysql.device.MesDeviceOutputLogMapper;
import cn.c2p.mes.module.mes.dal.mysql.device.MesDeviceShiftConfigMapper;
import cn.c2p.mes.module.mes.dal.mysql.device.dto.MesDeviceOutputDateAggDTO;
import cn.c2p.mes.module.mes.dal.mysql.device.dto.MesDeviceOutputHourAggDTO;
import cn.c2p.mes.module.mes.dal.mysql.device.dto.MesDeviceOutputProcedureAggDTO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class DeviceOutputDashboardServiceImpl implements DeviceOutputDashboardService {

    @Resource
    private MesDeviceMapper mesDeviceMapper;
    @Resource
    private MesDeviceShiftConfigMapper mesDeviceShiftConfigMapper;
    @Resource
    private MesDeviceOutputLogMapper mesDeviceOutputLogMapper;
    @Resource
    private MesDeviceOutputDailyMapper mesDeviceOutputDailyMapper;

    @Override
    public List<DeviceOutputBoardRespVO> listBoard(LocalDate workDate) {
        LocalDate d = workDate != null ? workDate : LocalDate.now();
        List<MesDeviceDO> devices = mesDeviceMapper.selectEnabledList();
        List<DeviceOutputBoardRespVO> out = new ArrayList<>();
        for (MesDeviceDO dev : devices) {
            DeviceOutputBoardRespVO vo = new DeviceOutputBoardRespVO();
            vo.setDeviceId(dev.getId());
            vo.setDeviceName(dev.getName());
            vo.setDeviceCode(dev.getCode());
            vo.setWorkDate(d);
            vo.setOnlineStatus(dev.getOnlineStatus());

            BigDecimal dayActual = mesDeviceOutputLogMapper.sumIncrementByDeviceAndDate(dev.getId(), d);
            if (dayActual == null) {
                dayActual = BigDecimal.ZERO;
            }
            vo.setActualQty(dayActual);

            MesDeviceShiftConfigDO active = mesDeviceShiftConfigMapper.selectActiveByDeviceId(dev.getId());
            if (active != null && Objects.equals(active.getWorkDate(), d)) {
                vo.setProcedureId(active.getProcedureId());
                vo.setProcedureName(active.getProcedureName());
                vo.setWorkOrderNo(active.getWorkOrderNo());
                vo.setProductName(active.getProductName());
                vo.setPlanQty(active.getPlanQty());
                vo.setShiftActualQty(active.getActualQty());
                vo.setProgressPercent(calcProgress(active.getActualQty(), active.getPlanQty()));
            } else {
                vo.setShiftActualQty(null);
                List<MesDeviceOutputDailyDO> dailies = mesDeviceOutputDailyMapper.selectListByDeviceAndWorkDate(dev.getId(), d);
                if (!dailies.isEmpty()) {
                    MesDeviceOutputDailyDO row = dailies.get(0);
                    vo.setProcedureId(row.getProcedureId());
                    vo.setProcedureName(row.getProcedureName());
                    vo.setWorkOrderNo(row.getWorkOrderNo());
                    vo.setProductName(row.getProductName());
                    vo.setPlanQty(row.getPlanQty());
                    vo.setProgressPercent(calcProgress(dayActual, row.getPlanQty()));
                } else {
                    vo.setProgressPercent(calcProgress(dayActual, null));
                }
            }
            out.add(vo);
        }
        return out;
    }

    @Override
    public List<DeviceOutputBoardRespVO> listByDevice(LocalDate workDate) {
        return listBoard(workDate);
    }

    @Override
    public List<DeviceOutputProcedureBoardRespVO> listByProcedure(LocalDate workDate) {
        LocalDate d = workDate != null ? workDate : LocalDate.now();
        List<MesDeviceOutputProcedureAggDTO> rows = mesDeviceOutputLogMapper.selectSumIncrementGroupByProcedure(d);
        return BeanUtils.toBean(rows, DeviceOutputProcedureBoardRespVO.class);
    }

    @Override
    public DeviceHourlyTrendRespVO hourlyTrend(Long deviceId, LocalDate workDate, Long procedureId) {
        LocalDate d = workDate != null ? workDate : LocalDate.now();
        List<MesDeviceOutputHourAggDTO> rows = mesDeviceOutputLogMapper.selectSumIncrementGroupByHour(deviceId, d, procedureId);
        List<BigDecimal> hours = new ArrayList<>(24);
        for (int i = 0; i < 24; i++) {
            hours.add(BigDecimal.ZERO);
        }
        for (MesDeviceOutputHourAggDTO row : rows) {
            if (row.getHourOfDay() == null) {
                continue;
            }
            int h = row.getHourOfDay();
            if (h >= 0 && h < 24) {
                BigDecimal q = row.getQty() != null ? row.getQty() : BigDecimal.ZERO;
                hours.set(h, q);
            }
        }
        DeviceHourlyTrendRespVO vo = new DeviceHourlyTrendRespVO();
        vo.setDeviceId(deviceId);
        vo.setWorkDate(d);
        vo.setProcedureId(procedureId);
        vo.setHourlyQty(hours);
        return vo;
    }

    @Override
    public List<DeviceRealtimeShiftRespVO> realtimeShiftStatus() {
        List<MesDeviceShiftConfigDO> shifts = mesDeviceShiftConfigMapper.selectListAllActive();
        List<DeviceRealtimeShiftRespVO> out = new ArrayList<>();
        for (MesDeviceShiftConfigDO s : shifts) {
            MesDeviceDO dev = mesDeviceMapper.selectById(s.getDeviceId());
            DeviceRealtimeShiftRespVO vo = new DeviceRealtimeShiftRespVO();
            vo.setShiftId(s.getId());
            vo.setDeviceId(s.getDeviceId());
            vo.setDeviceName(s.getDeviceName());
            vo.setWorkDate(s.getWorkDate());
            vo.setWorkOrderNo(s.getWorkOrderNo());
            vo.setProcedureName(s.getProcedureName());
            vo.setProductName(s.getProductName());
            vo.setPlanQty(s.getPlanQty());
            vo.setActualQty(s.getActualQty());
            vo.setProgressPercent(calcProgress(s.getActualQty(), s.getPlanQty()));
            vo.setShiftStartTime(s.getShiftStartTime());
            vo.setCounterMode(s.getCounterMode());
            if (dev != null) {
                vo.setDeviceCode(dev.getCode());
                vo.setOnlineStatus(dev.getOnlineStatus());
            }
            out.add(vo);
        }
        return out;
    }

    @Override
    public List<DeviceDailyTrendPointVO> dailyTrend(Long deviceId, Long procedureId, LocalDate startDate, LocalDate endDate) {
        LocalDate start = startDate != null ? startDate : LocalDate.now().minusDays(6);
        LocalDate end = endDate != null ? endDate : LocalDate.now();
        List<MesDeviceOutputDateAggDTO> rows = mesDeviceOutputLogMapper.selectSumIncrementGroupByWorkDate(deviceId, procedureId, start, end);
        return BeanUtils.toBean(rows, DeviceDailyTrendPointVO.class);
    }

    private static BigDecimal calcProgress(BigDecimal actual, BigDecimal plan) {
        if (actual == null || plan == null || plan.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        return actual.multiply(BigDecimal.valueOf(100)).divide(plan, 2, RoundingMode.HALF_UP);
    }
}
