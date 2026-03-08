package cn.c2p.mes.module.backend.insurance.mq.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BankBillRabbitConfig {

    // 定义队列名
    public static final String QUEUE_BANK_BILL = "queue.bank.bill.create";
    // 定义交换机名
    public static final String EXCHANGE_BANK_BILL = "exchange.bank.bill";
    // 定义路由键
    public static final String ROUTING_KEY_CREATE = "key.bank.bill.create";

    /**
     * 定义队列 (durable=true 持久化，保证RabbitMQ重启数据不丢)
     */
    @Bean
    public Queue bankBillQueue() {
        return new Queue(QUEUE_BANK_BILL, true);
    }

    /**
     * 定义直连交换机
     */
    @Bean
    public DirectExchange bankBillExchange() {
        return new DirectExchange(EXCHANGE_BANK_BILL, true, false);
    }

    /**
     * 将队列绑定到交换机
     */
    @Bean
    public Binding binding() {
        return BindingBuilder.bind(bankBillQueue())
                .to(bankBillExchange())
                .with(ROUTING_KEY_CREATE);
    }
}