package cn.c2p.mes.module.backend.dal.mysql.operationlog;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.backend.dal.dataobject.operationlog.OperationLogDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.backend.controller.admin.operationlog.vo.*;

/**
 * 轻MES-业务操作日志 Mapper
 *
 * @author QQ
 */
@Mapper
public interface OperationLogMapper extends BaseMapperX<OperationLogDO> {

    default PageResult<OperationLogDO> selectPage(OperationLogPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<OperationLogDO>()
                .eqIfPresent(OperationLogDO::getUserId, reqVO.getUserId())
                .eqIfPresent(OperationLogDO::getUserType, reqVO.getUserType())
                .eqIfPresent(OperationLogDO::getModule, reqVO.getModule())
                .eqIfPresent(OperationLogDO::getOperateType, reqVO.getOperateType())
                .eqIfPresent(OperationLogDO::getContent, reqVO.getContent())
                .eqIfPresent(OperationLogDO::getIp, reqVO.getIp())
                .betweenIfPresent(OperationLogDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(OperationLogDO::getId));
    }

}