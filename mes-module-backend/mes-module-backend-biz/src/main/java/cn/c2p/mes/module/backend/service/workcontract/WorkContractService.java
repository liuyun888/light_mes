package cn.c2p.mes.module.backend.service.workcontract;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.backend.controller.admin.workcontract.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.workcontract.WorkContractDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 轻MES-电子合同 Service 接口
 *
 * @author QQ
 */
public interface WorkContractService {

    /**
     * 创建轻MES-电子合同
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createWorkContract(@Valid WorkContractSaveReqVO createReqVO);

    /**
     * 更新轻MES-电子合同
     *
     * @param updateReqVO 更新信息
     */
    void updateWorkContract(@Valid WorkContractSaveReqVO updateReqVO);

    /**
     * 删除轻MES-电子合同
     *
     * @param id 编号
     */
    void deleteWorkContract(Long id);

    /**
     * 获得轻MES-电子合同
     *
     * @param id 编号
     * @return 轻MES-电子合同
     */
    WorkContractDO getWorkContract(Long id);

    /**
     * 获得轻MES-电子合同分页
     *
     * @param pageReqVO 分页查询
     * @return 轻MES-电子合同分页
     */
    PageResult<WorkContractDO> getWorkContractPage(WorkContractPageReqVO pageReqVO);

}