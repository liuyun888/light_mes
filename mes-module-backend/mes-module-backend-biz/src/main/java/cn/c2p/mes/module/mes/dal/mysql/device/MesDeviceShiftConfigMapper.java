package cn.c2p.mes.module.mes.dal.mysql.device;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDeviceShiftConfigPageReqVO;
import cn.c2p.mes.module.mes.dal.dataobject.device.MesDeviceShiftConfigDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface MesDeviceShiftConfigMapper extends BaseMapperX<MesDeviceShiftConfigDO> {

    default MesDeviceShiftConfigDO selectActiveByDeviceId(Long deviceId) {
        return selectOne(new LambdaQueryWrapperX<MesDeviceShiftConfigDO>()
                .eq(MesDeviceShiftConfigDO::getDeviceId, deviceId)
                .eq(MesDeviceShiftConfigDO::getStatus, 1));
    }

    /** 全部进行中班次（大屏实时） */
    default List<MesDeviceShiftConfigDO> selectListAllActive() {
        return selectList(new LambdaQueryWrapperX<MesDeviceShiftConfigDO>()
                .eq(MesDeviceShiftConfigDO::getStatus, 1)
                .orderByAsc(MesDeviceShiftConfigDO::getDeviceId)
                .orderByAsc(MesDeviceShiftConfigDO::getId));
    }

    default PageResult<MesDeviceShiftConfigDO> selectPage(MesDeviceShiftConfigPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MesDeviceShiftConfigDO>()
                .eqIfPresent(MesDeviceShiftConfigDO::getDeviceId, reqVO.getDeviceId())
                .betweenIfPresent(MesDeviceShiftConfigDO::getWorkDate, reqVO.getWorkDate())
                .eqIfPresent(MesDeviceShiftConfigDO::getStatus, reqVO.getStatus())
                .orderByDesc(MesDeviceShiftConfigDO::getId));
    }
}
