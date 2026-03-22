package cn.c2p.mes.module.mes.service.device;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDevicePointPageReqVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDevicePointRespVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDevicePointSaveReqVO;
import cn.c2p.mes.module.mes.dal.dataobject.device.MesDeviceDO;
import cn.c2p.mes.module.mes.dal.dataobject.device.MesDevicePointDO;
import cn.c2p.mes.module.mes.dal.mysql.device.MesDeviceMapper;
import cn.c2p.mes.module.mes.dal.mysql.device.MesDevicePointMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Objects;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.MES_DEVICE_NOT_EXISTS;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.MES_DEVICE_POINT_CODE_DUPLICATE;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.MES_DEVICE_POINT_NOT_EXISTS;

@Service
@Validated
public class MesDevicePointServiceImpl implements MesDevicePointService {

    @Resource
    private MesDevicePointMapper mesDevicePointMapper;
    @Resource
    private MesDeviceMapper mesDeviceMapper;

    @Override
    public Long createPoint(MesDevicePointSaveReqVO createReqVO) {
        validateDeviceExists(createReqVO.getDeviceId());
        validatePointCodeUnique(createReqVO.getDeviceId(), createReqVO.getPointCode(), null);
        MesDevicePointDO row = BeanUtils.toBean(createReqVO, MesDevicePointDO.class);
        applyDefaults(row);
        mesDevicePointMapper.insert(row);
        return row.getId();
    }

    @Override
    public void updatePoint(MesDevicePointSaveReqVO updateReqVO) {
        MesDevicePointDO db = validatePointExists(updateReqVO.getId());
        if (!Objects.equals(db.getDeviceId(), updateReqVO.getDeviceId())) {
            validateDeviceExists(updateReqVO.getDeviceId());
        }
        validatePointCodeUnique(updateReqVO.getDeviceId(), updateReqVO.getPointCode(), updateReqVO.getId());
        MesDevicePointDO updateObj = BeanUtils.toBean(updateReqVO, MesDevicePointDO.class);
        if (updateObj.getEnabled() == null) {
            updateObj.setEnabled(Boolean.TRUE);
        }
        mesDevicePointMapper.updateById(updateObj);
    }

    @Override
    public void deletePoint(Long id) {
        validatePointExists(id);
        mesDevicePointMapper.deleteById(id);
    }

    @Override
    public MesDevicePointRespVO getPoint(Long id) {
        MesDevicePointDO row = validatePointExists(id);
        return BeanUtils.toBean(row, MesDevicePointRespVO.class);
    }

    @Override
    public PageResult<MesDevicePointRespVO> getPointPage(MesDevicePointPageReqVO pageReqVO) {
        PageResult<MesDevicePointDO> page = mesDevicePointMapper.selectPage(pageReqVO);
        return BeanUtils.toBean(page, MesDevicePointRespVO.class);
    }

    @Override
    public List<MesDevicePointRespVO> listByDeviceId(Long deviceId) {
        validateDeviceExists(deviceId);
        List<MesDevicePointDO> list = mesDevicePointMapper.selectListByDeviceId(deviceId);
        return BeanUtils.toBean(list, MesDevicePointRespVO.class);
    }

    private void applyDefaults(MesDevicePointDO row) {
        if (row.getEnabled() == null) {
            row.setEnabled(Boolean.TRUE);
        }
        if (row.getAlarmEnabled() == null) {
            row.setAlarmEnabled(Boolean.FALSE);
        }
        if (row.getPointRole() == null) {
            row.setPointRole(0);
        }
    }

    private MesDeviceDO validateDeviceExists(Long deviceId) {
        MesDeviceDO d = mesDeviceMapper.selectById(deviceId);
        if (d == null) {
            throw exception(MES_DEVICE_NOT_EXISTS);
        }
        return d;
    }

    private MesDevicePointDO validatePointExists(Long id) {
        MesDevicePointDO p = mesDevicePointMapper.selectById(id);
        if (p == null) {
            throw exception(MES_DEVICE_POINT_NOT_EXISTS);
        }
        return p;
    }

    private void validatePointCodeUnique(Long deviceId, String pointCode, Long excludeId) {
        MesDevicePointDO exist = mesDevicePointMapper.selectByDeviceIdAndPointCode(deviceId, pointCode);
        if (exist == null) {
            return;
        }
        if (excludeId == null || !exist.getId().equals(excludeId)) {
            throw exception(MES_DEVICE_POINT_CODE_DUPLICATE);
        }
    }
}
