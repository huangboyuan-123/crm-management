package com.ruiyi.controller;

import com.ruiyi.common.Constants;
import com.ruiyi.common.Result;
import com.ruiyi.mapper.FollowUpMapper;
import com.ruiyi.mapper.PaymentPlanMapper;
import com.ruiyi.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpSession;
import java.util.*;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    @Autowired
    private FollowUpMapper followUpMapper;
    @Autowired
    private PaymentPlanMapper paymentPlanMapper;
    @Autowired
    private UserMapper userMapper;

    @RequestMapping("/getTodos.do")
    public Result getTodos(HttpSession session) {
        Object loginUserId = session.getAttribute(Constants.USER_SESSION_ID);
        Map<String, Object> data = new HashMap<>();

        // 待跟进客户数 (没有跟进记录的客户)
        int pendingFollowUp = 0;
        try {
            List<com.ruiyi.domain.User> users = userMapper.selectPublicPoolUsers();
            data.put("publicPoolCount", users.size());
        } catch (Exception e) {
            data.put("publicPoolCount", 0);
        }

        // 逾期回款
        try {
            List<com.ruiyi.domain.PaymentPlan> overdue = paymentPlanMapper.selectOverdue();
            data.put("overduePayments", overdue);
            data.put("overdueCount", overdue.size());
        } catch (Exception e) {
            data.put("overduePayments", new ArrayList<>());
            data.put("overdueCount", 0);
        }

        Result result = new Result();
        result.setData(data);
        return result;
    }
}
