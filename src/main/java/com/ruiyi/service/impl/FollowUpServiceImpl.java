package com.ruiyi.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruiyi.common.Constants;
import com.ruiyi.common.Result;
import com.ruiyi.domain.FollowUp;
import com.ruiyi.dto.FollowUpDto;
import com.ruiyi.mapper.FollowUpMapper;
import com.ruiyi.mapper.UserMapper;
import com.ruiyi.service.FollowUpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpSession;
import java.util.List;

@Service
@Transactional
public class FollowUpServiceImpl implements FollowUpService {

    @Autowired
    private FollowUpMapper followUpMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public Result findAll(Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<FollowUp> list = followUpMapper.selectAll();
        PageInfo<FollowUp> pageInfo = new PageInfo<>(list);
        Result result = new Result();
        result.setData(pageInfo.getList());
        result.setTotal(pageInfo.getTotal());
        return result;
    }

    @Override
    public Result findByUserId(Long userId, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<FollowUp> list = followUpMapper.selectByUserId(userId);
        PageInfo<FollowUp> pageInfo = new PageInfo<>(list);
        Result result = new Result();
        result.setData(pageInfo.getList());
        result.setTotal(pageInfo.getTotal());
        return result;
    }

    @Override
    public Result saveFollowUp(FollowUpDto dto, HttpSession session) {
        Object loginUserId = session.getAttribute(Constants.USER_SESSION_ID);
        FollowUp followUp = new FollowUp();
        followUp.setUserId(dto.getUserId());
        followUp.setMethod(dto.getMethod());
        followUp.setContent(dto.getContent());
        followUp.setNextTime(dto.getNextTime());
        followUp.setCreateBy(loginUserId != null ? Long.parseLong(loginUserId + "") : null);
        int i = followUpMapper.insert(followUp);
        if (i == 0) {
            return new Result(-1, "添加失败");
        }
        userMapper.updateFollowStatus(dto.getUserId(), "跟进中");
        return new Result();
    }

    @Override
    public Result removeFollowUp(Long id, HttpSession session) {
        int i = followUpMapper.delete(id);
        if (i == 0) {
            return new Result(-1, "删除失败");
        }
        return new Result();
    }
}
