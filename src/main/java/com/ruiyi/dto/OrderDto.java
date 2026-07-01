package com.ruiyi.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDto extends BaseDto {
    private Long id;
    private Long userId;
    private BigDecimal totalAmount;
    private String status;
    private String attachment;
    // 订单明细JSON字符串：productId1:quantity1:price1,productId2:quantity2:price2
    private String itemsJson;
    // 搜索条件
    private String customerName;
}
