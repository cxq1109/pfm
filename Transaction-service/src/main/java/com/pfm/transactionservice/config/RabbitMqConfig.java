package com.pfm.transactionservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    // 交换机
    public static final String TRANSACTION_EXCHANGE = "pfm.transaction.exchange";

    // 队列
    public static final String ACCOUNT_UPDATE_QUEUE = "pfm.account.update.queue";
    public static final String ACCOUNT_REFUND_QUEUE = "pfm.account.refund.queue";
    public static final String BUDGET_UPDATE_QUEUE = "pfm.budget.update.queue";
    public static final String BUDGET_REFUND_QUEUE = "pfm.budget.refund.queue";

    // 路由键
    public static final String ACCOUNT_UPDATE_RK = "account.update";
    public static final String ACCOUNT_REFUND_RK = "account.refund";
    public static final String BUDGET_UPDATE_RK = "budget.update";
    public static final String BUDGET_REFUND_RK = "budget.refund";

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
    public Queue budgetUpdateQueue() {
        return new Queue(BUDGET_UPDATE_QUEUE, true);
    }

    @Bean
    public Queue budgetRefundQueue() {
        return new Queue(BUDGET_REFUND_QUEUE, true);
    }

    @Bean
    public Binding bindAccountUpdate() {
        return BindingBuilder.bind(accountUpdateQueue()).to(transExchange()).with(ACCOUNT_UPDATE_RK);
    }

    @Bean
    public Binding bindAccountRefund() {
        return BindingBuilder.bind(accountRefundQueue()).to(transExchange()).with(ACCOUNT_REFUND_RK);
    }

    @Bean
    public Binding bindBudgetUpdate() {
        return BindingBuilder.bind(budgetUpdateQueue()).to(transExchange()).with(BUDGET_UPDATE_RK);
    }

    @Bean
    public Binding bindBudgetRefund() {
        return BindingBuilder.bind(budgetRefundQueue()).to(transExchange()).with(BUDGET_REFUND_RK);
    }
}
