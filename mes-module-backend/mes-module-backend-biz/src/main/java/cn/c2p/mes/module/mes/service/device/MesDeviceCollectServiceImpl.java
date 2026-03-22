package cn.c2p.mes.module.mes.service.device;

import cn.c2p.mes.module.mes.dal.dataobject.device.*;
import cn.c2p.mes.module.mes.dal.mysql.device.*;
import cn.c2p.mes.module.mes.dal.mysql.task.TaskMapper;
import cn.c2p.mes.module.mes.dal.mysql.workorder.WorkOrderMapper;
import cn.c2p.mes.module.mes.service.device.client.HslCommunicationBridgeClient;
import cn.c2p.mes.module.mes.service.device.vo.DeviceReadResultVO;
import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 采集核心：写采集日志、Redis 缓存、产量增量、任务/工单累计、简单阈值告警
 */
@Slf4j
@Service
public class MesDeviceCollectServiceImpl implements MesDeviceCollectService {

    private static final String KEY_POINT = "mes:device:point:value:";

    @Resource
    private MesDeviceMapper mesDeviceMapper;
    @Resource
    private MesDevicePointMapper mesDevicePointMapper;
    @Resource
    private MesDeviceCollectLogMapper mesDeviceCollectLogMapper;
    @Resource
    private MesDeviceAlarmMapper mesDeviceAlarmMapper;
    @Resource
    private MesDeviceShiftConfigMapper mesDeviceShiftConfigMapper;
    @Resource
    private MesDeviceOutputLogMapper mesDeviceOutputLogMapper;
    @Resource
    private TaskMapper taskMapper;
    @Resource
    private WorkOrderMapper workOrderMapper;
    @Resource
    private HslCommunicationBridgeClient bridgeClient;
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void collectDevice(Long deviceId) {
        MesDeviceDO device = mesDeviceMapper.selectById(deviceId);
        if (device == null || !Objects.equals(device.getStatus(), 1)) {
            return;
        }
        List<MesDevicePointDO> points = mesDevicePointMapper.selectListByDeviceId(deviceId);
        if (points.isEmpty()) {
            return;
        }
        List<DeviceReadResultVO> results = bridgeClient.readAllPoints(device, points);
        boolean anyOk = results.stream().anyMatch(DeviceReadResultVO::isSuccess);
        updateOnline(device, anyOk);

        MesDeviceShiftConfigDO shift = mesDeviceShiftConfigMapper.selectActiveByDeviceId(deviceId);

        for (DeviceReadResultVO result : results) {
            MesDevicePointDO point = findPoint(points, result.getPointId());
            if (point == null) {
                continue;
            }
            MesDeviceCollectLogDO logDO = buildCollectLog(device, point, result);
            mesDeviceCollectLogMapper.insert(logDO);

            if (result.isSuccess()) {
                try {
                    stringRedisTemplate.opsForValue().set(KEY_POINT + point.getId(), StrUtil.nullToEmpty(result.getEngValue()),
                            10, TimeUnit.MINUTES);
                } catch (Exception e) {
                    log.debug("redis cache skip: {}", e.getMessage());
                }
                checkAlarm(device, point, result);
                if (shift != null && Objects.equals(point.getPointRole(), 1)
                        && Objects.equals(shift.getOutputPointId(), point.getId())) {
                    handleOutputIncrement(device, point, shift, result);
                }
            }
        }
    }

    @Override
    public void collectAllEnabledDevices() {
        List<MesDeviceDO> list = mesDeviceMapper.selectEnabledList();
        for (MesDeviceDO d : list) {
            try {
                collectDevice(d.getId());
            } catch (Exception e) {
                log.warn("[DeviceCollect] device {} fail: {}", d.getId(), e.getMessage());
            }
        }
    }

    private void updateOnline(MesDeviceDO device, boolean anySuccess) {
        int want = anySuccess ? 1 : 2;
        if (!Objects.equals(device.getOnlineStatus(), want)) {
            MesDeviceDO u = new MesDeviceDO();
            u.setId(device.getId());
            u.setOnlineStatus(want);
            if (anySuccess) {
                u.setLastOnlineTime(LocalDateTime.now());
            }
            mesDeviceMapper.updateById(u);
            device.setOnlineStatus(want);
        }
    }

    private MesDeviceCollectLogDO buildCollectLog(MesDeviceDO device, MesDevicePointDO point, DeviceReadResultVO r) {
        MesDeviceCollectLogDO l = MesDeviceCollectLogDO.builder()
                .deviceId(device.getId())
                .deviceName(device.getName())
                .pointId(point.getId())
                .pointName(point.getPointName())
                .pointCode(point.getPointCode())
                .rawValue(r.getRawValue())
                .engValue(r.getEngValue())
                .unit(point.getUnit())
                .collectTime(LocalDateTime.now())
                .collectSuccess(r.isSuccess())
                .errorMsg(r.getErrorMsg())
                .alarmTriggered(false)
                .build();
        l.setCreator("system");
        l.setUpdater("system");
        return l;
    }

    private void checkAlarm(MesDeviceDO device, MesDevicePointDO point, DeviceReadResultVO r) {
        if (!Boolean.TRUE.equals(point.getAlarmEnabled())) {
            return;
        }
        try {
            BigDecimal v = new BigDecimal(r.getEngValue());
            if (point.getAlarmHigh() != null && v.compareTo(point.getAlarmHigh()) > 0) {
                insertAlarm(device, point, 1, v.toPlainString(), point.getAlarmHigh().toPlainString());
            }
            if (point.getAlarmLow() != null && v.compareTo(point.getAlarmLow()) < 0) {
                insertAlarm(device, point, 2, v.toPlainString(), point.getAlarmLow().toPlainString());
            }
        } catch (Exception ignored) {
        }
    }

    private void insertAlarm(MesDeviceDO device, MesDevicePointDO point, int type, String val, String threshold) {
        MesDeviceAlarmDO a = MesDeviceAlarmDO.builder()
                .deviceId(device.getId())
                .deviceName(device.getName())
                .pointId(point.getId())
                .pointName(point.getPointName())
                .alarmType(type)
                .alarmValue(val)
                .thresholdValue(threshold)
                .alarmTime(LocalDateTime.now())
                .alarmStatus(1)
                .build();
        a.setCreator("system");
        a.setUpdater("system");
        mesDeviceAlarmMapper.insert(a);
    }

    /**
     * 产量计数：1=累计（当前工程值 − 上次工程值）；2=瞬时（本次原始增量经量程换算后即为产量增量，与《11》文档一致）
     */
    private void handleOutputIncrement(MesDeviceDO device, MesDevicePointDO point,
                                       MesDeviceShiftConfigDO shift, DeviceReadResultVO r) {
        Integer mode = shift.getCounterMode();
        if (mode == null || mode == 1) {
            handleCumulativeOutput(device, point, shift, r);
        } else if (mode == 2) {
            handleInstantOutput(device, point, shift, r);
        }
    }

    /** 累计计数：增量 = 当前工程值 − 上次工程值（上次由 last_counter_value 经量程还原） */
    private void handleCumulativeOutput(MesDeviceDO device, MesDevicePointDO point,
                                        MesDeviceShiftConfigDO shift, DeviceReadResultVO r) {
        long curRaw;
        try {
            curRaw = new BigDecimal(StrUtil.blankToDefault(r.getRawValue(), "0").trim()).longValue();
        } catch (Exception e) {
            return;
        }
        BigDecimal engCur = new BigDecimal(StrUtil.blankToDefault(r.getEngValue(), "0"));
        BigDecimal engLast = scaledEng(shift.getLastCounterValue(), point);
        BigDecimal delta = engCur.subtract(engLast);
        if (delta.compareTo(BigDecimal.ZERO) < 0) {
            delta = BigDecimal.ZERO;
        }
        persistOutputIncrement(device, point, shift, curRaw, delta);
    }

    /**
     * 瞬时计数：PLC 本次读取的原始值表示本周期产量脉冲数，增量 = raw×factor+offset（与文档伪代码一致）
     */
    private void handleInstantOutput(MesDeviceDO device, MesDevicePointDO point,
                                     MesDeviceShiftConfigDO shift, DeviceReadResultVO r) {
        long curRaw;
        try {
            curRaw = new BigDecimal(StrUtil.blankToDefault(r.getRawValue(), "0").trim()).longValue();
        } catch (Exception e) {
            return;
        }
        BigDecimal factor = point.getScaleFactor() != null ? point.getScaleFactor() : BigDecimal.ONE;
        BigDecimal offset = point.getScaleOffset() != null ? point.getScaleOffset() : BigDecimal.ZERO;
        BigDecimal delta = BigDecimal.valueOf(curRaw).multiply(factor).add(offset);
        if (delta.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        persistOutputIncrement(device, point, shift, curRaw, delta);
    }

    private void persistOutputIncrement(MesDeviceDO device, MesDevicePointDO point,
                                        MesDeviceShiftConfigDO shift, long curRaw, BigDecimal delta) {
        MesDeviceOutputLogDO ol = MesDeviceOutputLogDO.builder()
                .shiftConfigId(shift.getId())
                .deviceId(device.getId())
                .workDate(shift.getWorkDate())
                .procedureId(shift.getProcedureId())
                .procedureName(shift.getProcedureName())
                .workOrderId(shift.getWorkOrderId())
                .taskId(shift.getTaskId())
                .collectTime(LocalDateTime.now())
                .counterRaw(curRaw)
                .incrementQty(delta)
                .collectSuccess(true)
                .build();
        ol.setCreator("system");
        ol.setUpdater("system");
        mesDeviceOutputLogMapper.insert(ol);

        MesDeviceShiftConfigDO u = new MesDeviceShiftConfigDO();
        u.setId(shift.getId());
        u.setLastCounterValue(curRaw);
        BigDecimal newActual = (shift.getActualQty() != null ? shift.getActualQty() : BigDecimal.ZERO).add(delta);
        u.setActualQty(newActual);
        mesDeviceShiftConfigMapper.updateById(u);
        shift.setLastCounterValue(curRaw);
        shift.setActualQty(newActual);

        if (delta.compareTo(BigDecimal.ZERO) > 0) {
            taskMapper.incrementGoodDefectQty(shift.getTaskId(), delta, BigDecimal.ZERO);
            workOrderMapper.incrementGoodDefectQty(shift.getWorkOrderId(), delta, BigDecimal.ZERO);
        }
    }

    private static BigDecimal scaledEng(long raw, MesDevicePointDO point) {
        BigDecimal factor = point.getScaleFactor() != null ? point.getScaleFactor() : BigDecimal.ONE;
        BigDecimal offset = point.getScaleOffset() != null ? point.getScaleOffset() : BigDecimal.ZERO;
        return BigDecimal.valueOf(raw).multiply(factor).add(offset).setScale(4, RoundingMode.HALF_UP);
    }

    private static MesDevicePointDO findPoint(List<MesDevicePointDO> points, Long pointId) {
        if (pointId == null) {
            return null;
        }
        for (MesDevicePointDO p : points) {
            if (pointId.equals(p.getId())) {
                return p;
            }
        }
        return null;
    }
}
