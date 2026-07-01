package com.ruiyi.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private Long id;
    private String username;
    //从后端到前端
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date birthday;
    private String sex;
    private String tel;
    private String profession;
    private Double sal;
    private String address;
    private String remark;

    private String name;
    private String loc;
    private Long deptId;

    // 新增字段
    private String source;       // 客户来源
    private String level;        // 客户等级(A/B/C/D)
    private String email;        // 邮箱
    private String followStatus; // 跟进状态
    private Long ownerId;        // 负责人ID
    private String ownerName;    // 负责人姓名(关联查询)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;     // 创建时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;     // 更新时间

}
