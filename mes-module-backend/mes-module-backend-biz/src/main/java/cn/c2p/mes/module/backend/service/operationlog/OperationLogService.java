package cn.c2p.mes.module.backend.service.operationlog;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.backend.controller.admin.operationlog.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.operationlog.OperationLogDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 轻MES-业务操作日志 Service 接口
 *
 * @author QQ
 */
public interface OperationLogService {

    /**
     * 创建轻MES-业务操作日志
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createOperationLog(@Valid OperationLogSaveReqVO createReqVO);

    /**
     * 更新轻MES-业务操作日志
     *
     * @param updateReqVO 更新信息
     */
    void updateOperationLog(@Valid OperationLogSaveReqVO updateReqVO);

    /**
     * 删除轻MES-业务操作日志
     *
     * @param id 编号
     */
    void deleteOperationLog(Long id);

    /**
     * 获得轻MES-业务操作日志
     *
     * @param id 编号
     * @return 轻MES-业务操作日志
     */
    OperationLogDO getOperationLog(Long id);

    /**
     * 获得轻MES-业务操作日志分页
     *
     * @param pageReqVO 分页查询
     * @return 轻MES-业务操作日志分页
     */
    PageResult<OperationLogDO> getOperationLogPage(OperationLogPageReqVO pageReqVO);

}