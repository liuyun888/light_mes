package cn.c2p.mes.module.mes.service.procedure;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.c2p.mes.module.mes.controller.admin.procedure.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.procedure.ProcedureDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.mes.dal.mysql.procedure.ProcedureMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 工序定义 Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class ProcedureServiceImpl implements ProcedureService {

    @Resource
    private ProcedureMapper procedureMapper;

    @Override
    public Long createProcedure(ProcedureSaveReqVO createReqVO) {
        // 插入
        ProcedureDO procedure = BeanUtils.toBean(createReqVO, ProcedureDO.class);
        procedureMapper.insert(procedure);
        // 返回
        return procedure.getId();
    }

    @Override
    public void updateProcedure(ProcedureSaveReqVO updateReqVO) {
        // 校验存在
        validateProcedureExists(updateReqVO.getId());
        // 更新
        ProcedureDO updateObj = BeanUtils.toBean(updateReqVO, ProcedureDO.class);
        procedureMapper.updateById(updateObj);
    }

    @Override
    public void deleteProcedure(Long id) {
        // 校验存在
        validateProcedureExists(id);
        // 删除
        procedureMapper.deleteById(id);
    }

    private void validateProcedureExists(Long id) {
        if (procedureMapper.selectById(id) == null) {
            throw exception(PROCEDURE_NOT_EXISTS);
        }
    }

    @Override
    public ProcedureDO getProcedure(Long id) {
        return procedureMapper.selectById(id);
    }

    @Override
    public PageResult<ProcedureDO> getProcedurePage(ProcedurePageReqVO pageReqVO) {
        return procedureMapper.selectPage(pageReqVO);
    }

}