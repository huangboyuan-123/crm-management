package com.ruiyi.dto;

import lombok.Data;

//分页的类
@Data
public class BaseDto {

    //页码
    private Integer pageNum = 1;

    //每页显示的条数
    private Integer pageSize = 10;

}
