package cn.c2p.mes.module.backend.dal.mysql.displaycolumns;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.backend.dal.dataobject.displaycolumns.DisplayColumnsDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.backend.controller.admin.displaycolumns.vo.*;

/**
 * 用户显示列设置 Mapper
 *
 * @author ZYQ
 */
@Mapper
public interface DisplayColumnsMapper extends BaseMapperX<DisplayColumnsDO> {

    default PageResult<DisplayColumnsDO> selectPage(DisplayColumnsPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<DisplayColumnsDO>()
                .eqIfPresent(DisplayColumnsDO::getApiKey, reqVO.getApiKey())
                .likeIfPresent(DisplayColumnsDO::getApiName, reqVO.getApiName())
                .eqIfPresent(DisplayColumnsDO::getContent, reqVO.getContent())
                .betweenIfPresent(DisplayColumnsDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(DisplayColumnsDO::getId));
    }

}