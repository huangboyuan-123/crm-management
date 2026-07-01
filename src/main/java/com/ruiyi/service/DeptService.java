package com.ruiyi.service;

import com.ruiyi.common.Result;
import com.ruiyi.dto.DeptDto;

public interface DeptService {

    //分页查询
    Result findDeptsByPage(Integer pageNum,Integer pageSize);

    //添加部门
    Result saveDept(DeptDto deptDto);

}
