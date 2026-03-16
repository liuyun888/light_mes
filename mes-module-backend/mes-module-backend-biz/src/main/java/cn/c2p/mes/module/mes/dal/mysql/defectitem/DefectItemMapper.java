package cn.c2p.mes.module.mes.dal.mysql.defectitem;

import java.util.List;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.defectitem.DefectItemDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.mes.controller.admin.defectitem.vo.DefectItemPageReqVO;

/**
 * 不良品项 Mapper
 *
 * @author QQ
 */
@Mapper
public interface DefectItemMapper extends BaseMapperX<DefectItemDO> {

    default PageResult<DefectItemDO> selectPage(DefectItemPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<DefectItemDO>()
                .likeIfPresent(DefectItemDO::getName, reqVO.getName())
                .eqIfPresent(DefectItemDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(DefectItemDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(DefectItemDO::getId));
    }

    default List<DefectItemDO> selectList() {
        return selectList(new LambdaQueryWrapperX<DefectItemDO>()
                .orderByAsc(DefectItemDO::getName));
    }

}