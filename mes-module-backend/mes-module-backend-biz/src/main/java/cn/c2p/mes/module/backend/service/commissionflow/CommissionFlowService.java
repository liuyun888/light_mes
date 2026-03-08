package cn.c2p.mes.module.backend.service.commissionflow;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.backend.controller.admin.commissionflow.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.commissionflow.CommissionFlowDO;
import cn.c2p.mes.module.backend.dal.dataobject.workorder.WorkOrderDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 轻MES-佣金流水 Service 接口
 *
 * @author QQ
 */
public interface CommissionFlowService {

    /**
     * 创建轻MES-佣金流水
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createCommissionFlow(@Valid CommissionFlowSaveReqVO createReqVO);

    /**
     * 更新轻MES-佣金流水
     *
     * @param updateReqVO 更新信息
     */
    void updateCommissionFlow(@Valid CommissionFlowSaveReqVO updateReqVO);

    /**
     * 删除轻MES-佣金流水
     *
     * @param id 编号
     */
    void deleteCommissionFlow(Long id);

    /**
     * 获得轻MES-佣金流水
     *
     * @param id 编号
     * @return 轻MES-佣金流水
     */
    CommissionFlowDO getCommissionFlow(Long id);

    /**
     * 获得轻MES-佣金流水分页
     *
     * @param pageReqVO 分页查询
     * @return 轻MES-佣金流水分页
     */
    PageResult<CommissionFlowDO> getCommissionFlowPage(CommissionFlowPageReqVO pageReqVO);

    /**
     * 根据工单生成一条佣金流水（确认完成时调用）
     *
     * @param order 工单
     * @return 佣金流水ID
     */
    Long createFromWorkOrder(WorkOrderDO order);

    /**
     * 同步佣金流水到保服（发送银行流水创建消息，状态改为处理中）
     *
     * @param id 佣金流水ID
     */
    void syncToInsurance(Long id);

    /**
     * 查询并更新单条佣金流水的远程支付状态
     *
     * @param id 佣金流水ID
     */
    void queryPaymentStatus(Long id);

    /**
     * 获取同步保服的返回信息和结果（含远程查询原始返回）
     *
     * @param id 佣金流水ID
     * @return 同步结果 VO
     */
    CommissionFlowSyncResultRespVO getSyncResult(Long id);

    /**
     * 获取佣金流水与保服接口交互的 API 调用日志列表
     *
     * @param commissionFlowId 佣金流水ID
     * @return API 调用日志列表
     */
    List<CommissionFlowApiLogRespVO> getApiLogs(Long commissionFlowId);

}