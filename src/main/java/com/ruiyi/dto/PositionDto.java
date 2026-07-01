package com.ruiyi.dto;

import com.ruiyi.dto.BaseDto;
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
public class PositionDto extends BaseDto {
    private Long id;
    @NotNull(message = "职位名称必须填写")
    @Pattern(regexp = ".{2,20}", message = "职位名称长度为2-20位字符")
    private String name;
    @NotNull(message = "部门必须选择")
    private Long deptId;
    private Integer sortOrder;
}
