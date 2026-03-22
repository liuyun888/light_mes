package cn.c2p.mes.module.mes.dal.mysql.customevent;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.customevent.CustomEventDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.mes.controller.admin.customevent.vo.*;

import java.util.List;

/**
 * 自定义事件规则（自动化触发配置） Mapper
 *
 * @author QQ
 */
@Mapper
public interface CustomEventMapper extends BaseMapperX<CustomEventDO> {

    default List<CustomEventDO> selectEnabledByTriggerForm(String triggerForm) {
        return selectList(new LambdaQueryWrapperX<CustomEventDO>()
                .eq(CustomEventDO::getStatus, 1)
                .eq(CustomEventDO::getTriggerForm, triggerForm)
                .orderByAsc(CustomEventDO::getSort)
                .orderByAsc(CustomEventDO::getId));
    }

    default PageResult<CustomEventDO> selectPage(CustomEventPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CustomEventDO>()
                .likeIfPresent(CustomEventDO::getName, reqVO.getName())
                .eqIfPresent(CustomEventDO::getStatus, reqVO.getStatus())
                .eqIfPresent(CustomEventDO::getTriggerForm, reqVO.getTriggerForm())
                .eqIfPresent(CustomEventDO::getTriggerCondition, reqVO.getTriggerCondition())
                .eqIfPresent(CustomEventDO::getExecForm, reqVO.getExecForm())
                .eqIfPresent(CustomEventDO::getExecAction, reqVO.getExecAction())
                .eqIfPresent(CustomEventDO::getExecFilter, reqVO.getExecFilter())
                .eqIfPresent(CustomEventDO::getSort, reqVO.getSort())
                .betweenIfPresent(CustomEventDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CustomEventDO::getId));
    }

}