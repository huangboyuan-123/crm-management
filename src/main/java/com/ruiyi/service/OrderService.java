package com.ruiyi.service;

import com.ruiyi.common.Result;
import com.ruiyi.dto.OrderDto;

import javax.servlet.http.HttpSession;

public interface OrderService {
    Result findAll(Integer pageNum, Integer pageSize);
    Result findById(Long id);
    Result saveOrder(OrderDto dto, HttpSession session);
    Result modifyStatus(Long id, String status, HttpSession session);
    Result removeOrder(Long id, HttpSession session);
}
