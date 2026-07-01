package com.ruiyi.service;

import com.ruiyi.common.Result;
import com.ruiyi.dto.PositionDto;

import javax.servlet.http.HttpSession;

public interface PositionService {
    Result findPositionsByPage(Integer pageNum, Integer pageSize);
    Result savePosition(PositionDto positionDto, HttpSession session);
    Result modifyPosition(PositionDto positionDto, HttpSession session);
    Result removePosition(Long id, HttpSession session);
    Result findAllPositions();
}
