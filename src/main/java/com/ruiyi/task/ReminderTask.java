package com.ruiyi.task;

import com.ruiyi.domain.Notification;
import com.ruiyi.domain.PaymentPlan;
import com.ruiyi.mapper.NotificationMapper;
import com.ruiyi.mapper.PaymentPlanMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 定时任务：检查逾期回款并发送通知
 */
@Component
public class ReminderTask {

    @Autowired
    private PaymentPlanMapper paymentPlanMapper;

    @Autowired
    private NotificationMapper notificationMapper;

    /**
     * 每天早上9点检查逾期回款
     */
    @Scheduled(cron = "0 0 9 * * ?")
    public void checkOverduePayments() {
        List<PaymentPlan> overdueList = paymentPlanMapper.selectOverdue();
        for (PaymentPlan plan : overdueList) {
            // 更新状态为逾期
            plan.setStatus("逾期");
            paymentPlanMapper.update(plan);

            // 发送通知（通知给超级管理员，这里简化处理）
            Notification notification = new Notification();
            notification.setUserId(1L); // 默认通知超级管理员
            notification.setTitle("回款逾期提醒");
            notification.setContent("客户【" + plan.getCustomerName() + "】的回款计划已逾期，" +
                    "计划金额：" + plan.getPlannedAmount() + "元，计划日期：" + plan.getPlannedDate());
            notification.setType("OVERDUE");
            notificationMapper.insert(notification);
        }
    }
}
