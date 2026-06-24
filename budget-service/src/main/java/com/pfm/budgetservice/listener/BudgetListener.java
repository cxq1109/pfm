package com.pfm.budgetservice.listener;

import com.pfm.budgetservice.service.BudgetService;
import com.pfm.pfmcommon.context.UserContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

@Component
public class BudgetListener {

    private static final Logger log = LoggerFactory.getLogger(BudgetListener.class);

    @Autowired
    private BudgetService budgetService;

    @RabbitListener(queues = "pfm.budget.update.queue")
    public void listenBudgetUpdate(Map<String, Object> msg) {
        Long userId = Long.valueOf(msg.get("userId").toString());
        Integer categoryId = Integer.valueOf(msg.get("categoryId").toString());
        BigDecimal amount = new BigDecimal(msg.get("amount").toString());

        UserContext.setUserId(userId);
        try {
            String result = budgetService.updateAndCheckBudget(userId, categoryId, amount);
            log.info("预算更新完成: {}", result);
        } catch (Exception e) {
            log.warn("MQ预算更新消息处理失败，该消息已被丢弃: userId={}, categoryId={}, reason={}",
                    userId, categoryId, e.getMessage());
        } finally {
            UserContext.clear();
        }
    }

    @RabbitListener(queues = "pfm.budget.refund.queue")
    public void listenBudgetRefund(Map<String, Object> msg) {
        Long userId = Long.valueOf(msg.get("userId").toString());
        Integer categoryId = Integer.valueOf(msg.get("categoryId").toString());
        BigDecimal amount = new BigDecimal(msg.get("amount").toString());
        String month = msg.get("month").toString();

        UserContext.setUserId(userId);
        try {
            budgetService.refundBudget(userId, categoryId, amount, month);
            log.info("预算回滚完成, month={}", month);
        } catch (Exception e) {
            log.warn("MQ预算回滚消息处理失败，该消息已被丢弃: userId={}, month={}, reason={}",
                    userId, month, e.getMessage());
        } finally {
            UserContext.clear();
        }
    }
}
