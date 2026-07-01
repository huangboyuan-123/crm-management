package com.ruiyi.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruiyi.common.Result;
import com.ruiyi.domain.Dept;
import com.ruiyi.dto.DeptDto;
import com.ruiyi.mapper.DeptMapper;
import com.ruiyi.service.DeptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DeptServiceImpl implements DeptService {

    @Autowired
    private DeptMapper deptMapper;

    @Override
    public Result findDeptsByPage(Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum,pageSize);
        List<Dept> deptList = deptMapper.selectDeptsByPage();
        PageInfo<Dept> pageInfo = new PageInfo<>(deptList);
        Result result = new Result();
        result.setData(pageInfo.getList());
        result.setTotal(pageInfo.getTotal());
        return result;
    }

    @Override
    public Result saveDept(DeptDto deptDto) {
        //判断要添加的这个部门是否存在
        int i = deptMapper.selectDeptNameIsExist(deptDto.getName());
        if(i == 1){
            return new Result(-1,"部门已经存在，不能重复添加!");
        }
        //添加
        int j = deptMapper.insertDept(deptDto);
        if(j == 0){
            return new Result(-1,"部门信息添加失败!");
        }
        return new Result();
    }

}
