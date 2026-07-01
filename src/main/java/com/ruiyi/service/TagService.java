package com.ruiyi.service;

import com.ruiyi.common.Result;
import com.ruiyi.dto.TagDto;

import javax.servlet.http.HttpSession;

public interface TagService {
    Result findAll(Integer pageNum, Integer pageSize);
    Result saveTag(TagDto tagDto, HttpSession session);
    Result modifyTag(TagDto tagDto, HttpSession session);
    Result removeTag(Long id, HttpSession session);
}
