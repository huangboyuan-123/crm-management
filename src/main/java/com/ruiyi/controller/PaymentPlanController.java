package com.ruiyi.controller;

import com.ruiyi.annotation.RequireRole;
import com.ruiyi.common.Result;
import com.ruiyi.dto.PaymentPlanDto;
import com.ruiyi.service.PaymentPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;

@RestController
@RequestMapping("/payment")
public class PaymentPlanController {

    @Autowired
    private PaymentPlanService paymentPlanService;

    @RequestMapping("/getPaymentsByPage.do")
    public Result getPaymentsByPage(Integer pageNum,
                                     @RequestParam(defaultValue = "10") Integer pageSize) {
        return paymentPlanService.findAll(pageNum, pageSize);
    }

    @PostMapping("/addPayment.do")
    @RequireRole("1")
    public Result addPayment(@Valid PaymentPlanDto dto, BindingResult br, HttpSession session) {
        if (br.hasErrors()) return Result.DATA_FORMAT_ERROR;
        return paymentPlanService.savePayment(dto, session);
    }

    @PostMapping("/editPayment.do")
    public Result editPayment(@Valid PaymentPlanDto dto, BindingResult br, HttpSession session) {
        if (br.hasErrors()) return Result.DATA_FORMAT_ERROR;
        return paymentPlanService.modifyPayment(dto, session);
    }

    @PostMapping("/markAsPaid.do")
    public Result markAsPaid(Long id, HttpSession session) {
        return paymentPlanService.markAsPaid(id, session);
    }

    @PostMapping("/cutPayment.do")
    @RequireRole("1")
    public Result cutPayment(Long id, HttpSession session) {
        return paymentPlanService.removePayment(id, session);
    }
}
