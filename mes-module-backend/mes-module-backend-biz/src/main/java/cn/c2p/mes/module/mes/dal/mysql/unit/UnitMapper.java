package cn.c2p.mes.module.mes.dal.mysql.unit;

import java.util.List;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.unit.UnitDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.mes.controller.admin.unit.vo.UnitPageReqVO;

/**
 * 计量单位 Mapper
 *
 * @author QQ
 */
@Mapper
public interface UnitMapper extends BaseMapperX<UnitDO> {

    default PageResult<UnitDO> selectPage(UnitPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<UnitDO>()
                .likeIfPresent(UnitDO::getName, reqVO.getName())
                .eqIfPresent(UnitDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(UnitDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(UnitDO::getId));
    }

    /**
     * 全量列表（下拉使用）
     */
    default List<UnitDO> selectList() {
        return selectList(new LambdaQueryWrapperX<UnitDO>()
                .orderByAsc(UnitDO::getName));
    }

}