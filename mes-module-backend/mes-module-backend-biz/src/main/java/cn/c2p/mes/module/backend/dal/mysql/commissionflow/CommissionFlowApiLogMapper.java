package cn.c2p.mes.module.backend.dal.mysql.commissionflow;

import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.module.backend.dal.dataobject.commissionflow.CommissionFlowApiLogDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CommissionFlowApiLogMapper extends BaseMapperX<CommissionFlowApiLogDO> {

    default List<CommissionFlowApiLogDO> selectListByCommissionFlowId(Long commissionFlowId) {
        return selectList(new LambdaQueryWrapperX<CommissionFlowApiLogDO>()
                .eq(CommissionFlowApiLogDO::getCommissionFlowId, commissionFlowId)
                .orderByAsc(CommissionFlowApiLogDO::getStepOrder));
    }
}
