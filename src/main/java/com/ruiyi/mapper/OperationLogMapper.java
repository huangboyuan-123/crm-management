package com.ruiyi.mapper;

import com.ruiyi.domain.OperationLog;
import com.ruiyi.dto.OperationLogSearchDto;

import java.util.List;

public interface OperationLogMapper {

    List<OperationLog> selectLogsByPage(OperationLogSearchDto searchDto);

    int insertLog(OperationLog operationLog);
}
