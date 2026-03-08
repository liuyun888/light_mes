package cn.c2p.mes.module.backend.service.workcontract;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.c2p.mes.module.backend.controller.admin.workcontract.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.workcontract.WorkContractDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.backend.dal.mysql.workcontract.WorkContractMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 轻MES-电子合同 Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class WorkContractServiceImpl implements WorkContractService {

    @Resource
    private WorkContractMapper workContractMapper;

    @Override
    public Long createWorkContract(WorkContractSaveReqVO createReqVO) {
        // 插入
        WorkContractDO workContract = BeanUtils.toBean(createReqVO, WorkContractDO.class);
        workContractMapper.insert(workContract);
        // 返回
        return workContract.getId();
    }

    @Override
    public void updateWorkContract(WorkContractSaveReqVO updateReqVO) {
        // 校验存在
        validateWorkContractExists(updateReqVO.getId());
        // 更新
        WorkContractDO updateObj = BeanUtils.toBean(updateReqVO, WorkContractDO.class);
        workContractMapper.updateById(updateObj);
    }

    @Override
    public void deleteWorkContract(Long id) {
        // 校验存在
        validateWorkContractExists(id);
        // 删除
        workContractMapper.deleteById(id);
    }

    private void validateWorkContractExists(Long id) {
        if (workContractMapper.selectById(id) == null) {
            throw exception(WORK_CONTRACT_NOT_EXISTS);
        }
    }

    @Override
    public WorkContractDO getWorkContract(Long id) {
        return workContractMapper.selectById(id);
    }

    @Override
    public PageResult<WorkContractDO> getWorkContractPage(WorkContractPageReqVO pageReqVO) {
        return workContractMapper.selectPage(pageReqVO);
    }

}