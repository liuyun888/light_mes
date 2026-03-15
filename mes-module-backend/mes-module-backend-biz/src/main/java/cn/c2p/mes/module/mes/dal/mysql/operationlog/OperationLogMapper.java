package cn.c2p.mes.module.mes.dal.mysql.operationlog;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.operationlog.OperationLogDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.mes.controller.admin.operationlog.vo.*;

/**
 * 操作日志（工单/任务/报工/库存变更记录） Mapper
 *
 * @author QQ
 */
@Mapper
public interface OperationLogMapper extends BaseMapperX<OperationLogDO> {

    default PageResult<OperationLogDO> selectPage(OperationLogPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<OperationLogDO>()
                .eqIfPresent(OperationLogDO::getBizType, reqVO.getBizType())
                .eqIfPresent(OperationLogDO::getBizId, reqVO.getBizId())
                .eqIfPresent(OperationLogDO::getBizNo, reqVO.getBizNo())
                .eqIfPresent(OperationLogDO::getOpType, reqVO.getOpType())
                .eqIfPresent(OperationLogDO::getOpUserId, reqVO.getOpUserId())
                .likeIfPresent(OperationLogDO::getOpUserName, reqVO.getOpUserName())
                .betweenIfPresent(OperationLogDO::getOpTime, reqVO.getOpTime())
                .eqIfPresent(OperationLogDO::getOpContent, reqVO.getOpContent())
                .orderByDesc(OperationLogDO::getId));
    }

}