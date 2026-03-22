package cn.c2p.mes.module.mes.service.device;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceShiftConfigPageReqVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceShiftConfigRespVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceShiftEndReqVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceShiftStartReqVO;
import cn.c2p.mes.module.mes.dal.dataobject.device.MesDeviceDO;
import cn.c2p.mes.module.mes.dal.dataobject.device.MesDeviceOutputDailyDO;
import cn.c2p.mes.module.mes.dal.dataobject.device.MesDevicePointDO;
import cn.c2p.mes.module.mes.dal.dataobject.device.MesDeviceShiftConfigDO;
import cn.c2p.mes.module.mes.dal.mysql.device.MesDeviceMapper;
import cn.c2p.mes.module.mes.dal.mysql.device.MesDeviceOutputDailyMapper;
import cn.c2p.mes.module.mes.dal.mysql.device.MesDeviceOutputLogMapper;
import cn.c2p.mes.module.mes.dal.mysql.device.MesDevicePointMapper;
import cn.c2p.mes.module.mes.dal.mysql.device.MesDeviceShiftConfigMapper;
import cn.c2p.mes.module.mes.service.device.client.HslCommunicationBridgeClient;
import cn.c2p.mes.module.mes.service.device.vo.DeviceReadResultVO;
import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

import static cn.c2p.mes.framework.common.exception.enums.GlobalErrorCodeConstants.BAD_REQUEST;
import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.MES_DEVICE_NOT_EXISTS;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.MES_DEVICE_POINT_NOT_EXISTS;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.MES_DEVICE_SHIFT_NOT_ACTIVE;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.MES_DEVICE_SHIFT_NOT_EXISTS;

@Service
@Validated
public class MesDeviceShiftConfigServiceImpl implements MesDeviceShiftConfigService {

    private static final int DAILY_SHIFT_TYPE = 4;

    @Resource
    private MesDeviceMapper mesDeviceMapper;
    @Resource
    private MesDevicePointMapper mesDevicePointMapper;
    @Resource
    private MesDeviceShiftConfigMapper mesDeviceShiftConfigMapper;
    @Resource
    private MesDeviceOutputLogMapper mesDeviceOutputLogMapper;
    @Resource
    private MesDeviceOutputDailyMapper mesDeviceOutputDailyMapper;
    @Resource
    private HslCommunicationBridgeClient hslCommunicationBridgeClient;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long startShift(MesDeviceShiftStartReqVO reqVO) {
        MesDeviceDO device = validateDeviceEnabled(reqVO.getDeviceId());
        MesDeviceShiftConfigDO active = mesDeviceShiftConfigMapper.selectActiveByDeviceId(device.getId());
        if (active != null) {
            endShiftAndAggregate(active.getId(), "新开班次自动结束上一班次");
        }
        MesDevicePointDO point = validateOutputPoint(device.getId(), reqVO.getOutputPointId());

        DeviceReadResultVO read = hslCommunicationBridgeClient.readPoint(device, point);
        long baseline = 0L;
        if (read.isSuccess()) {
            try {
                baseline = new BigDecimal(StrUtil.blankToDefault(read.getRawValue(), "0").trim()).longValue();
            } catch (Exception ignored) {
                baseline = 0L;
            }
        }

        LocalDate workDate = LocalDate.now();
        MesDeviceShiftConfigDO shift = MesDeviceShiftConfigDO.builder()
                .deviceId(device.getId())
                .deviceName(device.getName())
                .workDate(workDate)
                .shiftType(reqVO.getShiftType())
                .shiftStartTime(LocalDateTime.now())
                .workOrderId(reqVO.getWorkOrderId())
                .workOrderNo(reqVO.getWorkOrderNo())
                .taskId(reqVO.getTaskId())
                .procedureId(reqVO.getProcedureId())
                .procedureName(reqVO.getProcedureName())
                .productId(reqVO.getProductId())
                .productName(reqVO.getProductName())
                .outputPointId(point.getId())
                .outputPointCode(point.getPointCode())
                .counterMode(reqVO.getCounterMode())
                .baselineValue(baseline)
                .lastCounterValue(baseline)
                .planQty(reqVO.getPlanQty())
                .actualQty(BigDecimal.ZERO)
                .status(1)
                .remark(reqVO.getRemark())
                .build();
        mesDeviceShiftConfigMapper.insert(shift);
        return shift.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void endShift(MesDeviceShiftEndReqVO reqVO) {
        MesDeviceShiftConfigDO shift = mesDeviceShiftConfigMapper.selectById(reqVO.getId());
        if (shift == null) {
            throw exception(MES_DEVICE_SHIFT_NOT_EXISTS);
        }
        if (!Objects.equals(shift.getStatus(), 1)) {
            throw exception(MES_DEVICE_SHIFT_NOT_ACTIVE);
        }
        endShiftAndAggregate(reqVO.getId(), StrUtil.blankToDefault(reqVO.getEndReason(), "手动结束班次"));
    }

    @Override
    public MesDeviceShiftConfigRespVO getShift(Long id) {
        MesDeviceShiftConfigDO row = mesDeviceShiftConfigMapper.selectById(id);
        if (row == null) {
            throw exception(MES_DEVICE_SHIFT_NOT_EXISTS);
        }
        return BeanUtils.toBean(row, MesDeviceShiftConfigRespVO.class);
    }

    @Override
    public PageResult<MesDeviceShiftConfigRespVO> getShiftPage(MesDeviceShiftConfigPageReqVO pageReqVO) {
        PageResult<MesDeviceShiftConfigDO> page = mesDeviceShiftConfigMapper.selectPage(pageReqVO);
        return BeanUtils.toBean(page, MesDeviceShiftConfigRespVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refreshDailyAggregate(Long deviceId, LocalDate workDate, Long procedureId) {
        MesDeviceDO device = mesDeviceMapper.selectById(deviceId);
        if (device == null) {
            throw exception(MES_DEVICE_NOT_EXISTS);
        }
        BigDecimal sum = mesDeviceOutputLogMapper.sumIncrementQty(deviceId, workDate, procedureId);
        if (sum == null) {
            sum = BigDecimal.ZERO;
        }
        MesDeviceOutputDailyDO existing = mesDeviceOutputDailyMapper.selectByUnique(deviceId, workDate, procedureId, DAILY_SHIFT_TYPE);
        LocalDateTime now = LocalDateTime.now();
        if (existing == null) {
            MesDeviceOutputDailyDO row = MesDeviceOutputDailyDO.builder()
                    .deviceId(deviceId)
                    .deviceName(device.getName())
                    .deviceCode(device.getCode())
                    .workDate(workDate)
                    .shiftType(DAILY_SHIFT_TYPE)
                    .procedureId(procedureId)
                    .procedureName("")
                    .workOrderId(0L)
                    .workOrderNo(null)
                    .productName(null)
                    .planQty(BigDecimal.ZERO)
                    .actualQty(sum)
                    .lastAggregatedAt(now)
                    .build();
            mesDeviceOutputDailyMapper.insert(row);
        } else {
            MesDeviceOutputDailyDO up = new MesDeviceOutputDailyDO();
            up.setId(existing.getId());
            up.setActualQty(sum);
            up.setLastAggregatedAt(now);
            mesDeviceOutputDailyMapper.updateById(up);
        }
    }

    private void endShiftAndAggregate(Long shiftId, String endReason) {
        MesDeviceShiftConfigDO shift = mesDeviceShiftConfigMapper.selectById(shiftId);
        if (shift == null || !Objects.equals(shift.getStatus(), 1)) {
            return;
        }
        MesDeviceShiftConfigDO patch = new MesDeviceShiftConfigDO();
        patch.setId(shiftId);
        patch.setStatus(2);
        patch.setShiftEndTime(LocalDateTime.now());
        patch.setEndReason(endReason);
        mesDeviceShiftConfigMapper.updateById(patch);

        aggregateDailyForShift(shift);
    }

    private void aggregateDailyForShift(MesDeviceShiftConfigDO shift) {
        BigDecimal sum = mesDeviceOutputLogMapper.sumIncrementQty(shift.getDeviceId(), shift.getWorkDate(), shift.getProcedureId());
        if (sum == null) {
            sum = BigDecimal.ZERO;
        }
        MesDeviceDO device = mesDeviceMapper.selectById(shift.getDeviceId());
        if (device == null) {
            return;
        }
        MesDeviceOutputDailyDO existing = mesDeviceOutputDailyMapper.selectByUnique(
                shift.getDeviceId(), shift.getWorkDate(), shift.getProcedureId(), DAILY_SHIFT_TYPE);
        LocalDateTime now = LocalDateTime.now();
        BigDecimal plan = shift.getPlanQty() != null ? shift.getPlanQty() : BigDecimal.ZERO;
        if (existing == null) {
            MesDeviceOutputDailyDO row = MesDeviceOutputDailyDO.builder()
                    .deviceId(shift.getDeviceId())
                    .deviceName(device.getName())
                    .deviceCode(device.getCode())
                    .workDate(shift.getWorkDate())
                    .shiftType(DAILY_SHIFT_TYPE)
                    .procedureId(shift.getProcedureId())
                    .procedureName(shift.getProcedureName())
                    .workOrderId(shift.getWorkOrderId())
                    .workOrderNo(shift.getWorkOrderNo())
                    .productName(shift.getProductName())
                    .planQty(plan)
                    .actualQty(sum)
                    .lastAggregatedAt(now)
                    .build();
            mesDeviceOutputDailyMapper.insert(row);
        } else {
            MesDeviceOutputDailyDO up = new MesDeviceOutputDailyDO();
            up.setId(existing.getId());
            up.setActualQty(sum);
            up.setLastAggregatedAt(now);
            mesDeviceOutputDailyMapper.updateById(up);
        }
    }

    private MesDeviceDO validateDeviceEnabled(Long deviceId) {
        MesDeviceDO device = mesDeviceMapper.selectById(deviceId);
        if (device == null) {
            throw exception(MES_DEVICE_NOT_EXISTS);
        }
        if (!Objects.equals(device.getStatus(), 1)) {
            throw exception(BAD_REQUEST);
        }
        return device;
    }

    private MesDevicePointDO validateOutputPoint(Long deviceId, Long pointId) {
        MesDevicePointDO point = mesDevicePointMapper.selectById(pointId);
        if (point == null || !Objects.equals(point.getDeviceId(), deviceId)) {
            throw exception(MES_DEVICE_POINT_NOT_EXISTS);
        }
        if (!Objects.equals(point.getPointRole(), 1)) {
            throw exception(MES_DEVICE_POINT_NOT_EXISTS);
        }
        if (Boolean.FALSE.equals(point.getEnabled())) {
            throw exception(MES_DEVICE_POINT_NOT_EXISTS);
        }
        return point;
    }
}
