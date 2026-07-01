package com.ruiyi.service;

import com.ruiyi.common.Result;
import com.ruiyi.dto.FollowUpDto;

import javax.servlet.http.HttpSession;

public interface FollowUpService {
    Result findAll(Integer pageNum, Integer pageSize);
    Result findByUserId(Long userId, Integer pageNum, Integer pageSize);
    Result saveFollowUp(FollowUpDto dto, HttpSession session);
    Result removeFollowUp(Long id, HttpSession session);
}
