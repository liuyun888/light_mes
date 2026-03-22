package cn.c2p.mes.module.mes.dal.mysql.device;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceAlarmPageReqVO;
import cn.c2p.mes.module.mes.dal.dataobject.device.MesDeviceAlarmDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MesDeviceAlarmMapper extends BaseMapperX<MesDeviceAlarmDO> {

    default PageResult<MesDeviceAlarmDO> selectPage(MesDeviceAlarmPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MesDeviceAlarmDO>()
                .eqIfPresent(MesDeviceAlarmDO::getDeviceId, reqVO.getDeviceId())
                .eqIfPresent(MesDeviceAlarmDO::getAlarmStatus, reqVO.getAlarmStatus())
                .orderByDesc(MesDeviceAlarmDO::getAlarmTime));
    }
}
