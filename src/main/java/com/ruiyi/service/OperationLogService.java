package com.ruiyi.service;

import com.ruiyi.common.Result;
import com.ruiyi.dto.OperationLogSearchDto;

public interface OperationLogService {
    Result findLogsByPage(OperationLogSearchDto searchDto);
    void saveLog(String operator, String module, String action, String target, String ip);
}
