package com.ruiyi.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.util.Date;

//添加和修改时会用到这个类
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {

    private Long id;

    @NotNull(message = "姓名格式错误!")
    @Pattern(regexp = "[\\u4e00-\\u9fa5]{2,10}",message = "姓名格式错误!")
    private String username;

    //从前端到后端
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date birthday;

    @NotNull(message = "性别格式错误!")
    @Pattern(regexp = "[10]",message = "性别格式错误!")
    private String sex;

    @NotNull(message = "手机号格式错误!")
    @Pattern(regexp = "[1][3456789][0-9]{9}",message = "手机号格式错误!")
    private String tel;

    @NotNull(message = "职业格式错误!")
    @Pattern(regexp = "[123]",message = "职业格式错误!")
    private String profession;

    @Min(value = 0,message = "薪资格式错误!")
    private Double sal;

    @NotNull(message = "地址格式错误!")
    @Pattern(regexp = ".{6,20}",message = "地址格式错误!")
    private String address;
    private String remark;
    private Long deptId;

    // 新增字段
    private String source;
    private String level;
    private String email;
    private String followStatus;
    private Long ownerId;

}
