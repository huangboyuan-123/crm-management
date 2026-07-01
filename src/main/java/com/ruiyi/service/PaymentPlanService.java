package com.ruiyi.service;

import com.ruiyi.common.Result;
import com.ruiyi.dto.PaymentPlanDto;

import javax.servlet.http.HttpSession;

public interface PaymentPlanService {
    Result findAll(Integer pageNum, Integer pageSize);
    Result savePayment(PaymentPlanDto dto, HttpSession session);
    Result modifyPayment(PaymentPlanDto dto, HttpSession session);
    Result removePayment(Long id, HttpSession session);
    Result markAsPaid(Long id, HttpSession session);
}
