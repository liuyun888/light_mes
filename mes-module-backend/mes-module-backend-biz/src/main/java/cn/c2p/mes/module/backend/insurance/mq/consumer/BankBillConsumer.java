package cn.c2p.mes.module.backend.insurance.mq.consumer;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.c2p.mes.module.backend.dal.dataobject.commissionflow.CommissionFlowApiLogDO;
import cn.c2p.mes.module.backend.dal.dataobject.commissionflow.CommissionFlowDO;
import cn.c2p.mes.module.backend.dal.mysql.commissionflow.CommissionFlowApiLogMapper;
import cn.c2p.mes.module.backend.dal.mysql.commissionflow.CommissionFlowMapper;
import cn.c2p.mes.module.backend.insurance.bank.CreateBankBillResult;
import cn.c2p.mes.module.backend.insurance.bank.RemoteBankBillService;
import cn.c2p.mes.module.backend.insurance.mq.config.BankBillRabbitConfig;
import cn.c2p.mes.module.backend.insurance.mq.message.BankBillCreateMessage;
import com.rabbitmq.client.Channel;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@Component
public class BankBillConsumer {

    private static final String BUSINESS_NO_PREFIX = "CF";
    /** 佣金状态：1-处理中(已推保服) */
    private static final int STATUS_PROCESSING = 1;
    /** 佣金状态：4-同步失败（推保服接口失败，不无限重试） */
    private static final int STATUS_SYNC_FAIL = 4;

    @Resource
    private RemoteBankBillService remoteBankBillService;

    @Resource
    private CommissionFlowMapper commissionFlowMapper;

    @Resource
    private CommissionFlowApiLogMapper commissionFlowApiLogMapper;

    // 监听指定的队列
    @RabbitListener(queues = BankBillRabbitConfig.QUEUE_BANK_BILL)
    public void onMessage(Message message, Channel channel) throws IOException {
        String msgBody = new String(message.getBody());
        long deliveryTag = message.getMessageProperties().getDeliveryTag();

        BankBillCreateMessage billMsg = JSONUtil.toBean(msgBody, BankBillCreateMessage.class);
        log.info("【RabbitMQ】收到消息，单号：{}", billMsg.getBusinessNo());

        try {
            // 1. 组装请求体：仅包含非空字段，满足银行流水 API 必填/可选规范
            Map<String, Object> billData = buildBankBillRequestMap(billMsg);
            CreateBankBillResult result = remoteBankBillService.createBankBill(billData);

            Long flowId = parseCommissionFlowId(billMsg.getBusinessNo());

            // 2. 记录保服 API 调用日志
            if (flowId != null && result != null) {
                CommissionFlowApiLogDO logDO = CommissionFlowApiLogDO.builder()
                        .commissionFlowId(flowId)
                        .stepOrder(1)
                        .stepName("支付")
                        .url(result.getUrl())
                        .requestHeaders(result.getRequestHeaders())
                        .requestBody(result.getRequestBody())
                        .responseBody(result.getResponseBody())
                        .build();
                commissionFlowApiLogMapper.insert(logDO);
            }

            // 3. 远程调用成功：更新佣金流水状态为「处理中(已推保服)」
            if (flowId != null) {
                CommissionFlowDO update = new CommissionFlowDO();
                update.setId(flowId);
                update.setStatus(STATUS_PROCESSING);
                commissionFlowMapper.updateById(update);
            }

            channel.basicAck(deliveryTag, false);
            log.info("【RabbitMQ】消费成功，已ACK");

        } catch (Exception e) {
            log.error("【RabbitMQ】消费失败，单号：{}，原因：{}", billMsg.getBusinessNo(), e.getMessage());

            // 远程调用失败：将佣金流水标记为「同步失败」，记录失败原因（截断过长避免超字段长度），不 requeue 避免无限重试
            Long flowId = parseCommissionFlowId(billMsg.getBusinessNo());
            if (flowId != null) {
                String reason = e.getMessage();
                if (reason != null && reason.length() > 1000) {
                    reason = reason.substring(0, 1000);
                }
                CommissionFlowDO update = new CommissionFlowDO();
                update.setId(flowId);
                update.setStatus(STATUS_SYNC_FAIL);
                update.setFailReason(reason);
                commissionFlowMapper.updateById(update);
            }

            // 不 requeue，消息丢弃，用户可在列表点击「重新同步」重试
            channel.basicNack(deliveryTag, false, false);
        }
    }

    /**
     * 按银行流水 API 文档组装请求 Map，必填字段必传，可选字段仅非空时传入
     */
    private Map<String, Object> buildBankBillRequestMap(BankBillCreateMessage msg) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("businessNo", msg.getBusinessNo());
        map.put("orgId", msg.getOrgId());
        map.put("payeeName", msg.getPayeeName());
        map.put("payeeAccount", msg.getPayeeAccount());
        map.put("bankName", StrUtil.isNotBlank(msg.getBankName()) ? msg.getBankName() : "-");
        map.put("amount", msg.getAmount());
        map.put("payNumber", msg.getPayNumber());
        if (StrUtil.isNotBlank(msg.getRemark())) {
            map.put("remark", msg.getRemark());
        }
        if (StrUtil.isNotBlank(msg.getBillType())) {
            map.put("billType", msg.getBillType());
        }
        if (StrUtil.isNotBlank(msg.getMobileNumber())) {
            map.put("mobileNumber", msg.getMobileNumber());
        }
        return map;
    }

    /** 从保服业务单号解析佣金流水 ID，格式为 CF + id 或 CF + id + "-" + 时间戳 */
    private Long parseCommissionFlowId(String businessNo) {
        if (StrUtil.isBlank(businessNo) || !businessNo.startsWith(BUSINESS_NO_PREFIX)) {
            return null;
        }
        String suffix = businessNo.substring(BUSINESS_NO_PREFIX.length());
        int dash = suffix.indexOf('-');
        String idPart = dash >= 0 ? suffix.substring(0, dash) : suffix;
        try {
            return Long.parseLong(idPart);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}