package cn.c2p.mes.module.mes.dal.mysql.customform;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.customform.CustomFormDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.mes.controller.admin.customform.vo.*;

/**
 * 自定义表单单据（批量工单来源） Mapper
 *
 * @author QQ
 */
@Mapper
public interface CustomFormMapper extends BaseMapperX<CustomFormDO> {

    default PageResult<CustomFormDO> selectPage(CustomFormPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CustomFormDO>()
                .eqIfPresent(CustomFormDO::getFormType, reqVO.getFormType())
                .eqIfPresent(CustomFormDO::getFormNo, reqVO.getFormNo())
                .eqIfPresent(CustomFormDO::getStatus, reqVO.getStatus())
                .eqIfPresent(CustomFormDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(CustomFormDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CustomFormDO::getId));
    }

}