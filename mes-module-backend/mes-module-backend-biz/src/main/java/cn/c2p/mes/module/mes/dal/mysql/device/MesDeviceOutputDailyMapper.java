package cn.c2p.mes.module.mes.dal.mysql.device;

import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.module.mes.dal.dataobject.device.MesDeviceOutputDailyDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface MesDeviceOutputDailyMapper extends BaseMapperX<MesDeviceOutputDailyDO> {

    default MesDeviceOutputDailyDO selectByUnique(Long deviceId, LocalDate workDate, Long procedureId, Integer shiftType) {
        return selectOne(new LambdaQueryWrapperX<MesDeviceOutputDailyDO>()
                .eq(MesDeviceOutputDailyDO::getDeviceId, deviceId)
                .eq(MesDeviceOutputDailyDO::getWorkDate, workDate)
                .eq(MesDeviceOutputDailyDO::getProcedureId, procedureId)
                .eq(MesDeviceOutputDailyDO::getShiftType, shiftType));
    }

    default List<MesDeviceOutputDailyDO> selectListByWorkDate(LocalDate workDate) {
        return selectList(new LambdaQueryWrapperX<MesDeviceOutputDailyDO>()
                .eq(MesDeviceOutputDailyDO::getWorkDate, workDate)
                .orderByAsc(MesDeviceOutputDailyDO::getDeviceId));
    }

    default List<MesDeviceOutputDailyDO> selectListByDeviceAndWorkDate(Long deviceId, LocalDate workDate) {
        return selectList(new LambdaQueryWrapperX<MesDeviceOutputDailyDO>()
                .eq(MesDeviceOutputDailyDO::getDeviceId, deviceId)
                .eq(MesDeviceOutputDailyDO::getWorkDate, workDate)
                .eq(MesDeviceOutputDailyDO::getShiftType, 4)
                .orderByDesc(MesDeviceOutputDailyDO::getActualQty));
    }
}
