package cn.c2p.mes.module.backend.service.commissionflow;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.c2p.mes.module.backend.controller.admin.commissionflow.vo.CommissionFlowPageReqVO;
import cn.c2p.mes.module.backend.controller.admin.commissionflow.vo.CommissionFlowSaveReqVO;
import cn.c2p.mes.module.backend.controller.admin.commissionflow.vo.CommissionFlowSyncResultRespVO;
import cn.c2p.mes.module.backend.dal.dataobject.commissionflow.CommissionFlowDO;
import cn.c2p.mes.module.backend.dal.dataobject.taxconfig.TaxConfigDO;
import cn.c2p.mes.module.backend.dal.dataobject.workorder.WorkOrderDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.backend.controller.admin.commissionflow.vo.CommissionFlowApiLogRespVO;
import cn.c2p.mes.module.backend.dal.dataobject.commissionflow.CommissionFlowApiLogDO;
import cn.c2p.mes.module.backend.dal.mysql.commissionflow.CommissionFlowApiLogMapper;
import cn.c2p.mes.module.backend.dal.mysql.commissionflow.CommissionFlowMapper;
import cn.c2p.mes.module.backend.insurance.mq.message.BankBillCreateMessage;
import cn.c2p.mes.module.backend.insurance.mq.producer.BankBillProducer;
import cn.c2p.mes.module.backend.insurance.bank.RemoteBankBillService;
import cn.c2p.mes.module.backend.service.taxconfig.TaxConfigService;
import cn.c2p.mes.module.backend.service.userinfo.UserInfoService;
import cn.c2p.mes.module.backend.dal.dataobject.userinfo.UserInfoDO;
import cn.c2p.mes.module.backend.service.userannualincome.UserAnnualIncomeService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 轻MES-佣金流水 Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
@Slf4j
public class CommissionFlowServiceImpl implements CommissionFlowService {

    @Resource
    private CommissionFlowMapper commissionFlowMapper;

    @Resource
    private CommissionFlowApiLogMapper commissionFlowApiLogMapper;

    @Resource
    private TaxConfigService taxConfigService;

    @Resource
    private BankBillProducer bankBillProducer;

    @Resource
    private RemoteBankBillService remoteBankBillService;

    @Resource
    private UserInfoService userInfoService;

    @Resource
    private UserAnnualIncomeService userAnnualIncomeService;

    @Override
    public Long createCommissionFlow(CommissionFlowSaveReqVO createReqVO) {
        // 插入
        CommissionFlowDO commissionFlow = BeanUtils.toBean(createReqVO, CommissionFlowDO.class);
        commissionFlowMapper.insert(commissionFlow);
        // 返回
        return commissionFlow.getId();
    }

    @Override
    public void updateCommissionFlow(CommissionFlowSaveReqVO updateReqVO) {
        // 校验存在
        validateCommissionFlowExists(updateReqVO.getId());
        // 更新
        CommissionFlowDO updateObj = BeanUtils.toBean(updateReqVO, CommissionFlowDO.class);
        commissionFlowMapper.updateById(updateObj);
    }

    @Override
    public void deleteCommissionFlow(Long id) {
        // 校验存在
        validateCommissionFlowExists(id);
        // 删除
        commissionFlowMapper.deleteById(id);
    }

    private void validateCommissionFlowExists(Long id) {
        if (commissionFlowMapper.selectById(id) == null) {
            throw exception(COMMISSION_FLOW_NOT_EXISTS);
        }
    }

    @Override
    public CommissionFlowDO getCommissionFlow(Long id) {
        return commissionFlowMapper.selectById(id);
    }

    @Override
    public PageResult<CommissionFlowDO> getCommissionFlowPage(CommissionFlowPageReqVO pageReqVO) {
        return commissionFlowMapper.selectPage(pageReqVO);
    }

    /** 佣金状态：0-待同步（同步保服前） */
    private static final int STATUS_PENDING = 0;
    /** 佣金状态：1-处理中(已推保服) */
    private static final int STATUS_PROCESSING = 1;
    /** 佣金状态：2-发放成功 */
    private static final int STATUS_SUCCESS = 2;
    /** 佣金状态：3-发放失败 */
    private static final int STATUS_FAIL = 3;
    /** 佣金状态：4-同步失败（推保服接口失败，可重新同步） */
    private static final int STATUS_SYNC_FAIL = 4;
    /** 保服业务单号前缀 */
    private static final String BUSINESS_NO_PREFIX = "CF";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createFromWorkOrder(WorkOrderDO order) {
        BigDecimal amount = order.getAmount() != null ? order.getAmount() : BigDecimal.ZERO;
        // 个税计算的月份以任务订单的「创建时间」为准
        LocalDate effectiveDate = order.getCreateTime() != null ? order.getCreateTime().toLocalDate() : LocalDate.now();

        // 重要：查询该用户在该日期(任务订单的创建时间)之前，该笔之前的累计应纳税所得额（累计税前佣金）
        // 个税计算需要根据该人该佣金流水的结算日期( 任务订单的 "创建时间" )所在年份的累计收入来确认税费等级
        // 从用户年度累计收入统计表查询该年份的累计收入，然后减去该日期当天的佣金流水金额
        // 以获取该日期之前（不包括该日期）的累计收入
        BigDecimal cumulativeAmount = userAnnualIncomeService.getCumulativeAmountByUserIdAndDate(order.getUserId(), effectiveDate);

        // 计算总累计金额 = 历史累计 + 当前这笔
        BigDecimal totalCumulativeAmount = cumulativeAmount.add(amount);
        
        // 获取月份数（1-12）
        int month = effectiveDate.getMonthValue();
        
        // 累计应纳税所得额 = 年度累计报酬*0.8 - 5000*月份
        BigDecimal cumulativeTaxableAmount = taxConfigService.calcTaxableAmount(totalCumulativeAmount, month);
        
        // 根据累计应纳税所得额查找对应的税率配置（确定适用税率）
        TaxConfigDO taxConfig = taxConfigService.getTaxConfigForAmount(cumulativeTaxableAmount, effectiveDate);
        if (taxConfig == null) {
            throw exception(TAX_CONFIG_NOT_EXISTS);
        }
        
        BigDecimal taxRate = taxConfig.getTaxRate() != null ? taxConfig.getTaxRate() : BigDecimal.ZERO;
        // 累计应纳税额 = 累计应纳税所得额 * 税率
        BigDecimal cumulativeTaxAmount = cumulativeTaxableAmount.multiply(taxRate).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        if (cumulativeTaxAmount.compareTo(BigDecimal.ZERO) < 0) {
            cumulativeTaxAmount = BigDecimal.ZERO;
        }
        // 本期个税扣除额 = 累计应纳税额 - 累计已缴税额（上一期的累计应纳税额）
        BigDecimal previousCumulativeTaxAmount = commissionFlowMapper.getPreviousCumulativeTaxAmount(order.getUserId());
        BigDecimal taxAmount = cumulativeTaxAmount.subtract(previousCumulativeTaxAmount);
        if (taxAmount.compareTo(BigDecimal.ZERO) < 0) {
            taxAmount = BigDecimal.ZERO;
        }
        
        BigDecimal realAmount = amount.subtract(taxAmount);
        CommissionFlowDO flow = CommissionFlowDO.builder()
                .orderId(order.getId())
                .userId(order.getUserId())
                .deptId(order.getDeptId())
                .amount(amount)
                .taxAmount(taxAmount)
                .cumulativeTaxableAmount(cumulativeTaxableAmount)
                .cumulativeTaxAmount(cumulativeTaxAmount)
                .taxRate(taxConfig.getTaxRate())
                .quickDeduction(BigDecimal.ZERO)
                .realAmount(realAmount)
                .status(STATUS_PENDING)
                .build();
        commissionFlowMapper.insert(flow);
        
        // 优化：更新用户年度累计收入统计表（用于后续查询优化）
        userAnnualIncomeService.addCumulativeAmount(order.getUserId(), effectiveDate, amount);
        
        return flow.getId();
    }

    @Override
    public void syncToInsurance(Long id) {
        CommissionFlowDO flow = commissionFlowMapper.selectById(id);
        if (flow == null) {
            throw exception(COMMISSION_FLOW_NOT_EXISTS);
        }
        // 仅「待同步」或「同步失败」允许同步/重新同步
        if (flow.getStatus() == null
                || (flow.getStatus() != STATUS_PENDING && flow.getStatus() != STATUS_SYNC_FAIL)) {
            throw exception(COMMISSION_FLOW_STATUS_NOT_PENDING);
        }
        UserInfoDO user = userInfoService.getUserInfo(flow.getUserId());
        if (user == null) {
            throw exception(USER_INFO_NOT_EXISTS);
        }
        if (cn.hutool.core.util.StrUtil.isBlank(user.getBankCardNo()) || cn.hutool.core.util.StrUtil.isBlank(user.getRealName())) {
            throw exception(COMMISSION_FLOW_USER_BANK_INCOMPLETE);
        }
        // 业务单号每次唯一，避免保服「业务单号已存在」；格式 CF{流水ID}-{时间戳毫秒}
        String uniqueSuffix = String.valueOf(System.currentTimeMillis());
        String businessNo = BUSINESS_NO_PREFIX + flow.getId() + "-" + uniqueSuffix;
        BankBillCreateMessage msg = new BankBillCreateMessage();
        msg.setBusinessNo(businessNo);
        msg.setOrgId(flow.getDeptId());
        msg.setPayeeName(user.getRealName());
        msg.setPayeeAccount(user.getBankCardNo());
        msg.setBankName(cn.hutool.core.util.StrUtil.isNotBlank(user.getBankName()) ? user.getBankName() : "-");
        msg.setAmount(flow.getRealAmount());
        msg.setRemark("佣金流水-" + flow.getId());
        msg.setBillType("COMMISSION");
        // 付款凭证号每次唯一：yyyyMMddHHmmssSSS + 7位流水ID
        String payNumber = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS")) + String.format("%07d", flow.getId());
        msg.setPayNumber(payNumber);
        // 单笔超过5000元需传手机号（接口文档 V2.2）
        if (flow.getRealAmount() != null && flow.getRealAmount().compareTo(new BigDecimal("5000")) > 0) {
            msg.setMobileNumber(cn.hutool.core.util.StrUtil.isNotBlank(user.getMobile()) ? user.getMobile() : null);
        }
        // 保存本次使用的业务单号，供查询支付状态使用
        CommissionFlowDO updateSent = new CommissionFlowDO();
        updateSent.setId(flow.getId());
        updateSent.setSentBusinessNo(businessNo);
        commissionFlowMapper.updateById(updateSent);
        bankBillProducer.sendCreateMessage(msg);
        // 不在此处更新状态为「处理中」，由 MQ 消费端在远程接口调用成功后再更新；失败时由消费端回写失败原因
    }

    @Override
    public void queryPaymentStatus(Long id) {
        CommissionFlowDO flow = commissionFlowMapper.selectById(id);
        if (flow == null) {
            throw exception(COMMISSION_FLOW_NOT_EXISTS);
        }
        String businessNo = cn.hutool.core.util.StrUtil.isNotBlank(flow.getSentBusinessNo()) ? flow.getSentBusinessNo() : BUSINESS_NO_PREFIX + flow.getId();
        cn.hutool.json.JSONObject data = remoteBankBillService.queryRemotePaymentStatus(businessNo);
        if (data == null) {
            return;
        }
        String statusDesc = data.getStr("statusDesc");
        String failReason = data.getStr("failReason");
        String outTradeNo = data.getStr("outTradeNo");
        String batchNo = data.getStr("batchNo");
        Integer newStatus = null;
        
        // 根据保服返回的状态描述判断最终状态
        if (statusDesc != null) {
            String statusDescUpper = statusDesc.toUpperCase();
            // 成功状态：成功、SUCCESS
            if ("成功".equals(statusDesc) || "SUCCESS".equals(statusDescUpper)) {
                newStatus = STATUS_SUCCESS;
            }
            // 失败状态：失败、FAIL、审核不通过、审核通过但转账失败等
            else if ("失败".equals(statusDesc) || "FAIL".equals(statusDescUpper) 
                    || statusDesc.contains("不通过") || statusDesc.contains("失败") 
                    || statusDesc.contains("拒绝") || statusDesc.contains("驳回")) {
                newStatus = STATUS_FAIL;
            }
            // 待审核状态：保持处理中状态，不更新
            else if (statusDesc.contains("待审核") || statusDesc.contains("审核中") 
                    || "PENDING".equals(statusDescUpper) || "AUDITING".equals(statusDescUpper)) {
                // 保持处理中状态，不更新
                log.debug("流水 {} 状态为待审核，保持处理中状态", flow.getId());
                return;
            }
        }
        
        // 如果状态描述为空，但有失败原因，也认为是失败
        if (newStatus == null && cn.hutool.core.util.StrUtil.isNotBlank(failReason)) {
            newStatus = STATUS_FAIL;
        }
        
        // 更新状态
        if (newStatus != null) {
            CommissionFlowDO update = new CommissionFlowDO();
            update.setId(flow.getId());
            update.setStatus(newStatus);
            // 更新失败原因（如果有）
            if (cn.hutool.core.util.StrUtil.isNotBlank(failReason)) {
                update.setFailReason(failReason);
            } else if (newStatus == STATUS_SUCCESS) {
                // 成功时清空失败原因
                update.setFailReason(null);
            }
            // 更新第三方交易流水号（如果有）
            if (cn.hutool.core.util.StrUtil.isNotBlank(outTradeNo)) {
                update.setOutTradeNo(outTradeNo);
            }
            // 更新发放批次号（如果有）
            if (cn.hutool.core.util.StrUtil.isNotBlank(batchNo)) {
                update.setBatchNo(batchNo);
            }
            commissionFlowMapper.updateById(update);
            log.info("流水 {} 状态已更新: {} -> {}, failReason: {}", flow.getId(), flow.getStatus(), newStatus, failReason);
        } else {
            log.warn("流水 {} 查询到未知状态: statusDesc={}, failReason={}", flow.getId(), statusDesc, failReason);
        }
    }

    private static final String[] STATUS_TEXTS = {"待同步", "处理中(已推保服)", "发放成功", "发放失败", "同步失败"};

    @Override
    public CommissionFlowSyncResultRespVO getSyncResult(Long id) {
        CommissionFlowDO flow = commissionFlowMapper.selectById(id);
        if (flow == null) {
            throw exception(COMMISSION_FLOW_NOT_EXISTS);
        }
        CommissionFlowSyncResultRespVO vo = new CommissionFlowSyncResultRespVO();
        vo.setId(flow.getId());
        vo.setStatus(flow.getStatus());
        vo.setStatusText(flow.getStatus() != null && flow.getStatus() >= 0 && flow.getStatus() < STATUS_TEXTS.length
                ? STATUS_TEXTS[flow.getStatus()] : String.valueOf(flow.getStatus()));
        vo.setOutTradeNo(flow.getOutTradeNo());
        vo.setFailReason(flow.getFailReason());
        vo.setBatchNo(flow.getBatchNo());
        String businessNo = cn.hutool.core.util.StrUtil.isNotBlank(flow.getSentBusinessNo()) ? flow.getSentBusinessNo() : BUSINESS_NO_PREFIX + flow.getId();
        cn.hutool.json.JSONObject data = remoteBankBillService.queryRemotePaymentStatus(businessNo);
        vo.setRemoteResult(data != null ? cn.hutool.json.JSONUtil.toJsonPrettyStr(data) : null);
        // 最近一次接口调用响应（如支付/创建接口的返回），便于看到最新调用结果（如保服创建成功）
        List<CommissionFlowApiLogDO> apiLogs = commissionFlowApiLogMapper.selectListByCommissionFlowId(id);
        if (apiLogs != null && !apiLogs.isEmpty()) {
            CommissionFlowApiLogDO lastLog = apiLogs.get(apiLogs.size() - 1);
            String latestResponseBody = lastLog.getResponseBody();
            vo.setLatestApiResponse(latestResponseBody);
            // 如果最新一次接口调用成功（code:0 且 status:"00"），则清空失败原因
            if (cn.hutool.core.util.StrUtil.isNotBlank(latestResponseBody)) {
                try {
                    cn.hutool.json.JSONObject latestResponseJson = cn.hutool.json.JSONUtil.parseObj(latestResponseBody);
                    Integer code = latestResponseJson.getInt("code");
                    // 检查 code == 0 表示成功
                    if (code != null && code == 0) {
                        // 进一步检查 data.status == "00"（如果存在）
                        cn.hutool.json.JSONObject responseData = latestResponseJson.getJSONObject("data");
                        if (responseData != null) {
                            String status = responseData.getStr("status");
                            if ("00".equals(status)) {
                                // 最新一次同步成功，清空失败原因
                                vo.setFailReason(null);
                            }
                        } else {
                            // 如果没有 data 字段，code:0 就认为成功
                            vo.setFailReason(null);
                        }
                    }
                } catch (Exception e) {
                    // JSON 解析失败，忽略，保留原有失败原因
                }
            }
        }
        return vo;
    }

    @Override
    public List<CommissionFlowApiLogRespVO> getApiLogs(Long commissionFlowId) {
        List<CommissionFlowApiLogDO> list = commissionFlowApiLogMapper.selectListByCommissionFlowId(commissionFlowId);
        return BeanUtils.toBean(list, CommissionFlowApiLogRespVO.class);
    }

}