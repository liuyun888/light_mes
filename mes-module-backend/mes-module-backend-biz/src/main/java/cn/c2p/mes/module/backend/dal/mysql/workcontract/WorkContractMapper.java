package cn.c2p.mes.module.backend.dal.mysql.workcontract;

import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.backend.dal.dataobject.workcontract.WorkContractDO;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.backend.controller.admin.workcontract.vo.*;

/**
 * 轻MES-电子合同 Mapper
 *
 * @author QQ
 */
@Mapper
public interface WorkContractMapper extends BaseMapperX<WorkContractDO> {

    default PageResult<WorkContractDO> selectPage(WorkContractPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<WorkContractDO>()
                .eqIfPresent(WorkContractDO::getUserId, reqVO.getUserId())
                .eqIfPresent(WorkContractDO::getDeptId, reqVO.getDeptId())
                .eqIfPresent(WorkContractDO::getTaskId, reqVO.getTaskId())
                .eqIfPresent(WorkContractDO::getFadadaContractId, reqVO.getFadadaContractId())
                .eqIfPresent(WorkContractDO::getDownloadUrl, reqVO.getDownloadUrl())
                .eqIfPresent(WorkContractDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(WorkContractDO::getSignTime, reqVO.getSignTime())
                .betweenIfPresent(WorkContractDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(WorkContractDO::getId));
    }

}