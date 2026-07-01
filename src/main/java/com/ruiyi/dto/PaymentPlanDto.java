package com.ruiyi.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentPlanDto extends BaseDto {
    private Long id;
    @NotNull(message = "订单ID不能为空")
    private Long orderId;
    private BigDecimal plannedAmount;
    private BigDecimal actualAmount;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date plannedDate;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date paidDate;
    private String status;
    private String remark;
}
