package cn.c2p.mes.module.mes.service.device;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.framework.security.core.util.SecurityFrameworkUtils;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceAlarmConfirmReqVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceAlarmPageReqVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceAlarmRespVO;
import cn.c2p.mes.module.mes.dal.dataobject.device.MesDeviceAlarmDO;
import cn.c2p.mes.module.mes.dal.mysql.device.MesDeviceAlarmMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.MES_DEVICE_ALARM_NOT_EXISTS;

@Service
@Validated
public class MesDeviceAlarmServiceImpl implements MesDeviceAlarmService {

    @Resource
    private MesDeviceAlarmMapper mesDeviceAlarmMapper;

    @Override
    public PageResult<MesDeviceAlarmRespVO> getAlarmPage(MesDeviceAlarmPageReqVO pageReqVO) {
        PageResult<MesDeviceAlarmDO> page = mesDeviceAlarmMapper.selectPage(pageReqVO);
        return BeanUtils.toBean(page, MesDeviceAlarmRespVO.class);
    }

    @Override
    public void confirmAlarm(MesDeviceAlarmConfirmReqVO reqVO) {
        MesDeviceAlarmDO row = mesDeviceAlarmMapper.selectById(reqVO.getId());
        if (row == null) {
            throw exception(MES_DEVICE_ALARM_NOT_EXISTS);
        }
        MesDeviceAlarmDO up = new MesDeviceAlarmDO();
        up.setId(reqVO.getId());
        up.setAlarmStatus(3);
        up.setConfirmUserId(SecurityFrameworkUtils.getLoginUserId());
        up.setConfirmTime(LocalDateTime.now());
        up.setConfirmRemark(reqVO.getConfirmRemark());
        mesDeviceAlarmMapper.updateById(up);
    }
}
