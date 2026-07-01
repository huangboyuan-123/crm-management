package com.ruiyi.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruiyi.common.Constants;
import com.ruiyi.common.Result;
import com.ruiyi.domain.PaymentPlan;
import com.ruiyi.dto.PaymentPlanDto;
import com.ruiyi.mapper.PaymentPlanMapper;
import com.ruiyi.service.PaymentPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Service
@Transactional
public class PaymentPlanServiceImpl implements PaymentPlanService {

    @Autowired
    private PaymentPlanMapper paymentPlanMapper;

    @Override
    public Result findAll(Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<PaymentPlan> list = paymentPlanMapper.selectAll();
        PageInfo<PaymentPlan> pageInfo = new PageInfo<>(list);
        Result result = new Result();
        result.setData(pageInfo.getList());
        result.setTotal(pageInfo.getTotal());
        return result;
    }

    @Override
    public Result savePayment(PaymentPlanDto dto, HttpSession session) {
        String role = session.getAttribute(Constants.ROLE_SESSION_KEY) + "";
        if (!"1".equals(role)) {
            return new Result(-1, "只有超级管理员才能添加回款计划");
        }
        PaymentPlan plan = new PaymentPlan();
        plan.setOrderId(dto.getOrderId());
        plan.setPlannedAmount(dto.getPlannedAmount());
        plan.setActualAmount(dto.getActualAmount() == null ? BigDecimal.ZERO : dto.getActualAmount());
        plan.setPlannedDate(dto.getPlannedDate());
        plan.setPaidDate(dto.getPaidDate());
        plan.setStatus(dto.getStatus() == null ? "未回款" : dto.getStatus());
        plan.setRemark(dto.getRemark());
        int i = paymentPlanMapper.insert(plan);
        if (i == 0) return new Result(-1, "添加失败");
        return new Result();
    }

    @Override
    public Result modifyPayment(PaymentPlanDto dto, HttpSession session) {
        PaymentPlan plan = new PaymentPlan();
        plan.setId(dto.getId());
        plan.setPlannedAmount(dto.getPlannedAmount());
        plan.setActualAmount(dto.getActualAmount());
        plan.setPlannedDate(dto.getPlannedDate());
        plan.setPaidDate(dto.getPaidDate());
        plan.setStatus(dto.getStatus());
        plan.setRemark(dto.getRemark());
        int i = paymentPlanMapper.update(plan);
        if (i == 0) return new Result(-1, "修改失败");
        return new Result();
    }

    @Override
    public Result removePayment(Long id, HttpSession session) {
        int i = paymentPlanMapper.delete(id);
        if (i == 0) return new Result(-1, "删除失败");
        return new Result();
    }

    @Override
    public Result markAsPaid(Long id, HttpSession session) {
        PaymentPlan plan = new PaymentPlan();
        plan.setId(id);
        plan.setStatus("已回款");
        plan.setPaidDate(new Date());
        // 不修改 actual_amount，保持原样
        int i = paymentPlanMapper.update(plan);
        if (i == 0) return new Result(-1, "操作失败");
        return new Result();
    }
}
