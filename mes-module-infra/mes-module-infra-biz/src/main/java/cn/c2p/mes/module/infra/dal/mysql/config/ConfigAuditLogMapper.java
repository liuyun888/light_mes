package cn.c2p.mes.module.infra.dal.mysql.config;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.module.infra.dal.dataobject.config.ConfigAuditLogDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;

@Mapper
public interface ConfigAuditLogMapper extends BaseMapperX<ConfigAuditLogDO> {

    default PageResult<ConfigAuditLogDO> selectPage(Long configId, String operationType, 
                                                     LocalDateTime startTime, LocalDateTime endTime,
                                                     int pageNo, int pageSize) {
        cn.c2p.mes.framework.common.pojo.PageParam pageParam = 
                new cn.c2p.mes.framework.common.pojo.PageParam();
        pageParam.setPageNo(pageNo);
        pageParam.setPageSize(pageSize);
        return selectPage(pageParam, new LambdaQueryWrapperX<ConfigAuditLogDO>()
                .eqIfPresent(ConfigAuditLogDO::getConfigId, configId)
                .eqIfPresent(ConfigAuditLogDO::getOperationType, operationType)
                .betweenIfPresent(ConfigAuditLogDO::getCreateTime, startTime, endTime)
                .orderByDesc(ConfigAuditLogDO::getCreateTime));
    }

}
