package cn.c2p.mes.module.mes.dal.mysql.device;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.module.mes.controller.admin.device.vo.MesDevicePageReqVO;
import cn.c2p.mes.module.mes.dal.dataobject.device.MesDeviceDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface MesDeviceMapper extends BaseMapperX<MesDeviceDO> {

    default MesDeviceDO selectByCode(String code) {
        return selectOne(MesDeviceDO::getCode, code);
    }

    default List<MesDeviceDO> selectEnabledList() {
        return selectList(new LambdaQueryWrapperX<MesDeviceDO>()
                .eq(MesDeviceDO::getStatus, 1)
                .orderByAsc(MesDeviceDO::getId));
    }

    default PageResult<MesDeviceDO> selectPage(MesDevicePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MesDeviceDO>()
                .likeIfPresent(MesDeviceDO::getName, reqVO.getName())
                .likeIfPresent(MesDeviceDO::getCode, reqVO.getCode())
                .eqIfPresent(MesDeviceDO::getStatus, reqVO.getStatus())
                .eqIfPresent(MesDeviceDO::getWorkshop, reqVO.getWorkshop())
                .orderByDesc(MesDeviceDO::getId));
    }
}
