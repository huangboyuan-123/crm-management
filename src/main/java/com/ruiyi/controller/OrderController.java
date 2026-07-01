package com.ruiyi.controller;

import com.ruiyi.common.Result;
import com.ruiyi.dto.OrderDto;
import com.ruiyi.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;

@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @RequestMapping("/getOrdersByPage.do")
    public Result getOrdersByPage(Integer pageNum,
                                   @RequestParam(defaultValue = "10") Integer pageSize) {
        return orderService.findAll(pageNum, pageSize);
    }

    @RequestMapping("/getOrderDetail.do")
    public Result getOrderDetail(Long id) {
        return orderService.findById(id);
    }

    @PostMapping("/addOrder.do")
    public Result addOrder(OrderDto dto, HttpSession session) {
        return orderService.saveOrder(dto, session);
    }

    @PostMapping("/editOrderStatus.do")
    public Result editOrderStatus(Long id, String status, HttpSession session) {
        return orderService.modifyStatus(id, status, session);
    }

    @PostMapping("/cutOrder.do")
    public Result cutOrder(Long id, HttpSession session) {
        return orderService.removeOrder(id, session);
    }
}
