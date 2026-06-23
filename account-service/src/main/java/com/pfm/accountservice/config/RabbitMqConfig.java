package com.pfm.accountservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    public static final String TRANSACTION_EXCHANGE = "pfm.transaction.exchange";
    public static final String ACCOUNT_UPDATE_QUEUE = "pfm.account.update.queue";
    public static final String ACCOUNT_REFUND_QUEUE = "pfm.account.refund.queue";
    public static final String ACCOUNT_UPDATE_RK = "account.update";
    public static final String ACCOUNT_REFUND_RK = "account.refund";

    @Bean
    public DirectExchange transExchange() {
        return new DirectExchange(TRANSACTION_EXCHANGE, true, false);
    }

    @Bean
    public Queue accountUpdateQueue() {
        return new Queue(ACCOUNT_UPDATE_QUEUE, true);
    }

    @Bean
    public Queue accountRefundQueue() {
        return new Queue(ACCOUNT_REFUND_QUEUE, true);
    }

    @Bean
    public Binding bindAccountUpdate() {
        return BindingBuilder.bind(accountUpdateQueue()).to(transExchange()).with(ACCOUNT_UPDATE_RK);
    }

    @Bean
    public Binding bindAccountRefund() {
        return BindingBuilder.bind(accountRefundQueue()).to(transExchange()).with(ACCOUNT_REFUND_RK);
    }
}
