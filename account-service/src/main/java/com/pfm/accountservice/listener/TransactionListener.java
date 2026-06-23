package com.pfm.accountservice.listener;

import com.pfm.accountservice.Service.AccountService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

@Component
public class TransactionListener {

    private static final Logger log = LoggerFactory.getLogger(TransactionListener.class);

    @Autowired
    private AccountService accountService;

    @RabbitListener(queues = "pfm.account.update.queue")
    public void listenAccountUpdate(Map<String, Object> msg) {
        Long accountId = Long.valueOf(msg.get("accountId").toString());
        BigDecimal amount = new BigDecimal(msg.get("amount").toString());
        accountService.updateBalance(accountId, amount);
        log.info("账户余额更新成功, accountId={}, amount={}", accountId, amount);
    }

    @RabbitListener(queues = "pfm.account.refund.queue")
    public void listenAccountRefund(Map<String, Object> msg) {
        Long accountId = Long.valueOf(msg.get("accountId").toString());
        BigDecimal amount = new BigDecimal(msg.get("amount").toString());
        accountService.refundBalance(accountId, amount);
        log.info("账户余额退回成功, accountId={}, amount={}", accountId, amount);
    }
}
