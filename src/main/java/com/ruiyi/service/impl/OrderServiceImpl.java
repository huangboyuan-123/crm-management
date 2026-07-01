package com.ruiyi.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruiyi.common.Constants;
import com.ruiyi.common.Result;
import com.ruiyi.domain.OrderInfo;
import com.ruiyi.domain.OrderItem;
import com.ruiyi.dto.OrderDto;
import com.ruiyi.mapper.OrderMapper;
import com.ruiyi.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Override
    public Result findAll(Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<OrderInfo> list = orderMapper.selectAll();
        PageInfo<OrderInfo> pageInfo = new PageInfo<>(list);
        Result result = new Result();
        result.setData(pageInfo.getList());
        result.setTotal(pageInfo.getTotal());
        return result;
    }

    @Override
    public Result findById(Long id) {
        OrderInfo order = orderMapper.selectById(id);
        if (order != null) {
            List<OrderItem> items = orderMapper.selectItemsByOrderId(id);
            order.setItems(items);
        }
        Result result = new Result();
        result.setData(order);
        return result;
    }

    @Override
    public Result saveOrder(OrderDto dto, HttpSession session) {
        Object loginUserId = session.getAttribute(Constants.USER_SESSION_ID);
        OrderInfo order = new OrderInfo();
        order.setUserId(dto.getUserId());
        order.setStatus(dto.getStatus() == null ? "进行中" : dto.getStatus());
        order.setAttachment(dto.getAttachment());
        order.setCreateBy(loginUserId != null ? Long.parseLong(loginUserId + "") : null);
        order.setTotalAmount(BigDecimal.ZERO);

        int i = orderMapper.insert(order);
        if (i == 0) return new Result(-1, "创建订单失败");

        // 解析订单明细
        BigDecimal total = BigDecimal.ZERO;
        if (dto.getItemsJson() != null && !dto.getItemsJson().isEmpty()) {
            String[] items = dto.getItemsJson().split(",");
            for (String item : items) {
                String[] parts = item.split(":");
                if (parts.length >= 3) {
                    OrderItem oi = new OrderItem();
                    oi.setOrderId(order.getId());
                    oi.setProductId(Long.parseLong(parts[0]));
                    oi.setQuantity(Integer.parseInt(parts[1]));
                    oi.setPrice(new BigDecimal(parts[2]));
                    orderMapper.insertItem(oi);
                    total = total.add(oi.getPrice().multiply(new BigDecimal(oi.getQuantity())));
                }
            }
        }

        // 更新总金额
        order.setTotalAmount(total);
        return new Result();
    }

    @Override
    public Result modifyStatus(Long id, String status, HttpSession session) {
        int i = orderMapper.updateStatus(id, status);
        if (i == 0) return new Result(-1, "修改失败");
        return new Result();
    }

    @Override
    public Result removeOrder(Long id, HttpSession session) {
        orderMapper.deleteItems(id);
        int i = orderMapper.delete(id);
        if (i == 0) return new Result(-1, "删除失败");
        return new Result();
    }
}
