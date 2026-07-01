package com.ruiyi.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TagDto extends BaseDto {
    private Long id;
    @NotNull(message = "标签名称必须填写")
    @Pattern(regexp = ".{1,50}", message = "标签名称长度为1-50位字符")
    private String name;
    private String type;
}
