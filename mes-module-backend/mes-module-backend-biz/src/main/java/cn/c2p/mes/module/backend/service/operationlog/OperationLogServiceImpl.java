package cn.c2p.mes.module.backend.service.operationlog;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.c2p.mes.module.backend.controller.admin.operationlog.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.operationlog.OperationLogDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.backend.dal.mysql.operationlog.OperationLogMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 轻MES-业务操作日志 Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class OperationLogServiceImpl implements OperationLogService {

    @Resource
    private OperationLogMapper operationLogMapper;

    @Override
    public Long createOperationLog(OperationLogSaveReqVO createReqVO) {
        // 插入
        OperationLogDO operationLog = BeanUtils.toBean(createReqVO, OperationLogDO.class);
        operationLogMapper.insert(operationLog);
        // 返回
        return operationLog.getId();
    }

    @Override
    public void updateOperationLog(OperationLogSaveReqVO updateReqVO) {
        // 校验存在
        validateOperationLogExists(updateReqVO.getId());
        // 更新
        OperationLogDO updateObj = BeanUtils.toBean(updateReqVO, OperationLogDO.class);
        operationLogMapper.updateById(updateObj);
    }

    @Override
    public void deleteOperationLog(Long id) {
        // 校验存在
        validateOperationLogExists(id);
        // 删除
        operationLogMapper.deleteById(id);
    }

    private void validateOperationLogExists(Long id) {
        if (operationLogMapper.selectById(id) == null) {
            throw exception(OPERATION_LOG_NOT_EXISTS);
        }
    }

    @Override
    public OperationLogDO getOperationLog(Long id) {
        return operationLogMapper.selectById(id);
    }

    @Override
    public PageResult<OperationLogDO> getOperationLogPage(OperationLogPageReqVO pageReqVO) {
        return operationLogMapper.selectPage(pageReqVO);
    }

}