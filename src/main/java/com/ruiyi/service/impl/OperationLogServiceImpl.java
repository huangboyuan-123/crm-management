package com.ruiyi.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruiyi.common.Result;
import com.ruiyi.domain.OperationLog;
import com.ruiyi.dto.OperationLogSearchDto;
import com.ruiyi.mapper.OperationLogMapper;
import com.ruiyi.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OperationLogServiceImpl implements OperationLogService {

    @Autowired
    private OperationLogMapper operationLogMapper;

    @Override
    public Result findLogsByPage(OperationLogSearchDto searchDto) {
        PageHelper.startPage(searchDto.getPageNum(), searchDto.getPageSize());
        List<OperationLog> list = operationLogMapper.selectLogsByPage(searchDto);
        PageInfo<OperationLog> pageInfo = new PageInfo<>(list);
        Result result = new Result();
        result.setData(pageInfo.getList());
        result.setTotal(pageInfo.getTotal());
        return result;
    }

    @Override
    public void saveLog(String operator, String module, String action, String target, String ip) {
        OperationLog log = new OperationLog();
        log.setOperator(operator);
        log.setModule(module);
        log.setAction(action);
        log.setTarget(target);
        log.setIp(ip);
        operationLogMapper.insertLog(log);
    }
}
