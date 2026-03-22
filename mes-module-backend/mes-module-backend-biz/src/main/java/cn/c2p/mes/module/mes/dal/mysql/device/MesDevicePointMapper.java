package cn.c2p.mes.module.mes.dal.mysql.device;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDevicePointPageReqVO;
import cn.c2p.mes.module.mes.dal.dataobject.device.MesDevicePointDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface MesDevicePointMapper extends BaseMapperX<MesDevicePointDO> {

    default MesDevicePointDO selectByDeviceIdAndPointCode(Long deviceId, String pointCode) {
        return selectOne(new LambdaQueryWrapperX<MesDevicePointDO>()
                .eq(MesDevicePointDO::getDeviceId, deviceId)
                .eq(MesDevicePointDO::getPointCode, pointCode));
    }

    default List<MesDevicePointDO> selectListByDeviceId(Long deviceId) {
        return selectList(new LambdaQueryWrapperX<MesDevicePointDO>()
                .eq(MesDevicePointDO::getDeviceId, deviceId)
                .orderByAsc(MesDevicePointDO::getDisplayOrder)
                .orderByAsc(MesDevicePointDO::getId));
    }

    default PageResult<MesDevicePointDO> selectPage(MesDevicePointPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MesDevicePointDO>()
                .eqIfPresent(MesDevicePointDO::getDeviceId, reqVO.getDeviceId())
                .likeIfPresent(MesDevicePointDO::getPointName, reqVO.getPointName())
                .eqIfPresent(MesDevicePointDO::getPointRole, reqVO.getPointRole())
                .orderByAsc(MesDevicePointDO::getDisplayOrder)
                .orderByAsc(MesDevicePointDO::getId));
    }
}
