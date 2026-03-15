package cn.c2p.mes.module.mes.dal.mysql.task;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.task.TaskDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.mes.controller.admin.task.vo.*;

/**
 * 工序任务（工单下每道工序对应一条记录） Mapper
 *
 * @author QQ
 */
@Mapper
public interface TaskMapper extends BaseMapperX<TaskDO> {

    default PageResult<TaskDO> selectPage(TaskPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<TaskDO>()
                .eqIfPresent(TaskDO::getWorkOrderId, reqVO.getWorkOrderId())
                .eqIfPresent(TaskDO::getProcedureId, reqVO.getProcedureId())
                .likeIfPresent(TaskDO::getProcedureName, reqVO.getProcedureName())
                .eqIfPresent(TaskDO::getSeq, reqVO.getSeq())
                .eqIfPresent(TaskDO::getStatus, reqVO.getStatus())
                .eqIfPresent(TaskDO::getPricingType, reqVO.getPricingType())
                .eqIfPresent(TaskDO::getPlanQty, reqVO.getPlanQty())
                .eqIfPresent(TaskDO::getGoodQty, reqVO.getGoodQty())
                .eqIfPresent(TaskDO::getDefectQty, reqVO.getDefectQty())
                .eqIfPresent(TaskDO::getReportRatio, reqVO.getReportRatio())
                .eqIfPresent(TaskDO::getAssigneeIds, reqVO.getAssigneeIds())
                .eqIfPresent(TaskDO::getPlanStart, reqVO.getPlanStart())
                .eqIfPresent(TaskDO::getPlanEnd, reqVO.getPlanEnd())
                .betweenIfPresent(TaskDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(TaskDO::getId));
    }

}