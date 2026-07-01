package com.ruiyi.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.math.BigDecimal;

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDto extends BaseDto {
    private Long id;
    @NotNull(message = "产品名称必须填写")
    @Pattern(regexp = ".{1,100}", message = "产品名称长度为1-100位")
    private String name;
    private String category;
    private BigDecimal price;
    private Integer stock;
    private String description;
}
