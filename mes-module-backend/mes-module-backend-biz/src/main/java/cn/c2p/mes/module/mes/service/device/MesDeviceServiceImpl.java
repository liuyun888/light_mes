package cn.c2p.mes.module.mes.service.device;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDevicePageReqVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceRespVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceSaveReqVO;
import cn.c2p.mes.module.mes.dal.dataobject.device.MesDeviceDO;
import cn.c2p.mes.module.mes.dal.mysql.device.MesDeviceMapper;
import cn.c2p.mes.module.mes.service.device.client.HslCommunicationBridgeClient;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.MES_DEVICE_CODE_DUPLICATE;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.MES_DEVICE_NOT_EXISTS;

@Service
@Validated
public class MesDeviceServiceImpl implements MesDeviceService {

    @Resource
    private MesDeviceMapper mesDeviceMapper;
    @Resource
    private HslCommunicationBridgeClient hslCommunicationBridgeClient;

    @Override
    public Long createDevice(MesDeviceSaveReqVO createReqVO) {
        validateCodeUnique(null, createReqVO.getCode());
        MesDeviceDO row = BeanUtils.toBean(createReqVO, MesDeviceDO.class);
        if (row.getStatus() == null) {
            row.setStatus(1);
        }
        if (row.getOnlineStatus() == null) {
            row.setOnlineStatus(0);
        }
        mesDeviceMapper.insert(row);
        return row.getId();
    }

    @Override
    public void updateDevice(MesDeviceSaveReqVO updateReqVO) {
        MesDeviceDO db = validateDeviceExists(updateReqVO.getId());
        validateCodeUnique(updateReqVO.getId(), updateReqVO.getCode());
        MesDeviceDO updateObj = BeanUtils.toBean(updateReqVO, MesDeviceDO.class);
        updateObj.setOnlineStatus(db.getOnlineStatus());
        updateObj.setLastOnlineTime(db.getLastOnlineTime());
        mesDeviceMapper.updateById(updateObj);
    }

    @Override
    public void deleteDevice(Long id) {
        validateDeviceExists(id);
        mesDeviceMapper.deleteById(id);
    }

    @Override
    public MesDeviceRespVO getDevice(Long id) {
        MesDeviceDO row = validateDeviceExists(id);
        return BeanUtils.toBean(row, MesDeviceRespVO.class);
    }

    @Override
    public PageResult<MesDeviceRespVO> getDevicePage(MesDevicePageReqVO pageReqVO) {
        PageResult<MesDeviceDO> page = mesDeviceMapper.selectPage(pageReqVO);
        return BeanUtils.toBean(page, MesDeviceRespVO.class);
    }

    @Override
    public boolean pingDevice(Long id) {
        MesDeviceDO device = validateDeviceExists(id);
        return hslCommunicationBridgeClient.testConnection(device);
    }

    private MesDeviceDO validateDeviceExists(Long id) {
        MesDeviceDO row = mesDeviceMapper.selectById(id);
        if (row == null) {
            throw exception(MES_DEVICE_NOT_EXISTS);
        }
        return row;
    }

    private void validateCodeUnique(Long id, String code) {
        MesDeviceDO exist = mesDeviceMapper.selectByCode(code);
        if (exist == null) {
            return;
        }
        if (id == null || !exist.getId().equals(id)) {
            throw exception(MES_DEVICE_CODE_DUPLICATE);
        }
    }
}
