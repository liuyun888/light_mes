package cn.c2p.mes.module.mes.service.device;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceCollectLogPageReqVO;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceCollectLogRespVO;
import cn.c2p.mes.module.mes.dal.dataobject.device.MesDeviceCollectLogDO;
import cn.c2p.mes.module.mes.dal.mysql.device.MesDeviceCollectLogMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class MesDeviceCollectLogServiceImpl implements MesDeviceCollectLogService {

    @Resource
    private MesDeviceCollectLogMapper mesDeviceCollectLogMapper;

    @Override
    public PageResult<MesDeviceCollectLogRespVO> getCollectLogPage(MesDeviceCollectLogPageReqVO pageReqVO) {
        PageResult<MesDeviceCollectLogDO> page = mesDeviceCollectLogMapper.selectPage(pageReqVO);
        return BeanUtils.toBean(page, MesDeviceCollectLogRespVO.class);
    }
}
