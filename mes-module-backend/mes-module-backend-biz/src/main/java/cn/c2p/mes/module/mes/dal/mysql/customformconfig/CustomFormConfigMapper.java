package cn.c2p.mes.module.mes.dal.mysql.customformconfig;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.customformconfig.CustomFormConfigDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.mes.controller.admin.customformconfig.vo.*;

/**
 * 自定义表单配置（功能开关） Mapper
 *
 * @author QQ
 */
@Mapper
public interface CustomFormConfigMapper extends BaseMapperX<CustomFormConfigDO> {

    default PageResult<CustomFormConfigDO> selectPage(CustomFormConfigPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CustomFormConfigDO>()
                .eqIfPresent(CustomFormConfigDO::getFormType, reqVO.getFormType())
                .eqIfPresent(CustomFormConfigDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(CustomFormConfigDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CustomFormConfigDO::getId));
    }

}