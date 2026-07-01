package com.ruiyi.controller;

import com.ruiyi.common.Result;
import com.ruiyi.dto.DeptDto;
import com.ruiyi.service.DeptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;


@RestController
@RequestMapping("/dept")
public class DeptController {

    @Autowired
    private DeptService deptService;

    @RequestMapping("/getDeptsByPage.do")
    public Result getDeptsByPage(
            @RequestParam(required = false,defaultValue = "1") Integer pageNum,
            @RequestParam(required = false,defaultValue = "10") Integer pageSize
    ){
        return deptService.findDeptsByPage(pageNum,pageSize);
    }

    @RequestMapping("/addDepts.do")
    public Result addDepts(@Valid DeptDto deptDto, BindingResult br){
        if(br.hasErrors()){
            return Result.DATA_FORMAT_ERROR;
        }
        return deptService.saveDept(deptDto);
    }

}
