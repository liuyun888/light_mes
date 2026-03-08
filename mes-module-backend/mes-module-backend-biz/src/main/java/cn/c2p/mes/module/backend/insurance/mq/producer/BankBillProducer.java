package cn.c2p.mes.module.backend.insurance.mq.producer;

import cn.c2p.mes.module.backend.insurance.mq.config.BankBillRabbitConfig;
import cn.c2p.mes.module.backend.insurance.mq.message.BankBillCreateMessage;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class BankBillProducer {

    @Resource
    private RabbitTemplate rabbitTemplate;

    public void sendCreateMessage(BankBillCreateMessage message) {

        rabbitTemplate.convertAndSend(
                BankBillRabbitConfig.EXCHANGE_BANK_BILL, // 交换机
                BankBillRabbitConfig.ROUTING_KEY_CREATE, // 路由键
                message
        );
        log.info("【RabbitMQ】消息发送成功，单号：{}", message.getBusinessNo());
    }
}