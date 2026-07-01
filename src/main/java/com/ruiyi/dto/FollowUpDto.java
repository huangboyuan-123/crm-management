package com.ruiyi.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.util.Date;

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FollowUpDto extends BaseDto {
    private Long id;
    @NotNull(message = "客户ID不能为空")
    private Long userId;
    @NotNull(message = "跟进方式不能为空")
    private String method;
    private String content;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date nextTime;
    // 搜索条件
    private String customerName;
}
