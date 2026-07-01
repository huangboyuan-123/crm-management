package com.ruiyi.controller;

import com.ruiyi.annotation.RequireRole;
import com.ruiyi.common.Result;
import com.ruiyi.dto.OperationLogSearchDto;
import com.ruiyi.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/log")
@RequireRole("1")
public class OperationLogController {

    @Autowired
    private OperationLogService operationLogService;

    @RequestMapping("/getLogsByPage.do")
    public Result getLogsByPage(OperationLogSearchDto searchDto) {
        return operationLogService.findLogsByPage(searchDto);
    }
}
