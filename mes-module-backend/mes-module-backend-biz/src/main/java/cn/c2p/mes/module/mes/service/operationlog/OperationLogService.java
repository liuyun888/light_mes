package cn.c2p.mes.module.mes.service.operationlog;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.mes.controller.admin.operationlog.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.operationlog.OperationLogDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 操作日志（工单/任务/报工/库存变更记录） Service 接口
 *
 * @author QQ
 */
public interface OperationLogService {

    /**
     * 创建操作日志（工单/任务/报工/库存变更记录）
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createOperationLog(@Valid OperationLogSaveReqVO createReqVO);

    /**
     * 更新操作日志（工单/任务/报工/库存变更记录）
     *
     * @param updateReqVO 更新信息
     */
    void updateOperationLog(@Valid OperationLogSaveReqVO updateReqVO);

    /**
     * 删除操作日志（工单/任务/报工/库存变更记录）
     *
     * @param id 编号
     */
    void deleteOperationLog(Long id);

    /**
     * 获得操作日志（工单/任务/报工/库存变更记录）
     *
     * @param id 编号
     * @return 操作日志（工单/任务/报工/库存变更记录）
     */
    OperationLogDO getOperationLog(Long id);

    /**
     * 获得操作日志（工单/任务/报工/库存变更记录）分页
     *
     * @param pageReqVO 分页查询
     * @return 操作日志（工单/任务/报工/库存变更记录）分页
     */
    PageResult<OperationLogDO> getOperationLogPage(OperationLogPageReqVO pageReqVO);

}