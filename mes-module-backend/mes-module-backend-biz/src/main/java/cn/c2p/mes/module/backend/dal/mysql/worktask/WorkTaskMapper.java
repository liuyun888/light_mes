package cn.c2p.mes.module.backend.dal.mysql.worktask;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.backend.dal.dataobject.worktask.WorkTaskDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.backend.controller.admin.worktask.vo.*;

/**
 * 轻MES-任务 Mapper
 *
 * @author QQ
 */
@Mapper
public interface WorkTaskMapper extends BaseMapperX<WorkTaskDO> {

    default PageResult<WorkTaskDO> selectPage(WorkTaskPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<WorkTaskDO>()
                .eqIfPresent(WorkTaskDO::getDeptId, reqVO.getDeptId())
                .eqIfPresent(WorkTaskDO::getTitle, reqVO.getTitle())
                .eqIfPresent(WorkTaskDO::getContent, reqVO.getContent())
                .eqIfPresent(WorkTaskDO::getPrice, reqVO.getPrice())
                .eqIfPresent(WorkTaskDO::getTotalNum, reqVO.getTotalNum())
                .eqIfPresent(WorkTaskDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(WorkTaskDO::getDeadlineTime, reqVO.getDeadlineTime())
                .eqIfPresent(WorkTaskDO::getContractTemplateId, reqVO.getContractTemplateId())
                .betweenIfPresent(WorkTaskDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(WorkTaskDO::getId));
    }

}