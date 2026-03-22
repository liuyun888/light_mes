package cn.c2p.mes.module.mes.dal.mysql.device;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceCollectLogPageReqVO;
import cn.c2p.mes.module.mes.dal.dataobject.device.MesDeviceCollectLogDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MesDeviceCollectLogMapper extends BaseMapperX<MesDeviceCollectLogDO> {

    default PageResult<MesDeviceCollectLogDO> selectPage(MesDeviceCollectLogPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MesDeviceCollectLogDO>()
                .eqIfPresent(MesDeviceCollectLogDO::getDeviceId, reqVO.getDeviceId())
                .eqIfPresent(MesDeviceCollectLogDO::getPointId, reqVO.getPointId())
                .betweenIfPresent(MesDeviceCollectLogDO::getCollectTime, reqVO.getCollectTime())
                .orderByDesc(MesDeviceCollectLogDO::getCollectTime));
    }
}
