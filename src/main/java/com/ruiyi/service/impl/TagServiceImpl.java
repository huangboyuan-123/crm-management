package com.ruiyi.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruiyi.common.Constants;
import com.ruiyi.common.Result;
import com.ruiyi.domain.Tag;
import com.ruiyi.dto.TagDto;
import com.ruiyi.mapper.TagMapper;
import com.ruiyi.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpSession;
import java.util.List;

@Service
@Transactional
public class TagServiceImpl implements TagService {

    @Autowired
    private TagMapper tagMapper;

    @Override
    public Result findAll(Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Tag> list = tagMapper.selectAll();
        PageInfo<Tag> pageInfo = new PageInfo<>(list);
        Result result = new Result();
        result.setData(pageInfo.getList());
        result.setTotal(pageInfo.getTotal());
        return result;
    }

    @Override
    public Result saveTag(TagDto tagDto, HttpSession session) {
        String role = session.getAttribute(Constants.ROLE_SESSION_KEY) + "";
        if (!"1".equals(role)) {
            return new Result(-1, "你不是超级管理员，没有此操作的权限");
        }
        int n = tagMapper.selectByName(tagDto.getName());
        if (n > 0) {
            return new Result(-1, "该标签已存在");
        }
        Tag tag = new Tag();
        tag.setName(tagDto.getName());
        tag.setType(tagDto.getType() == null ? "CUSTOMER" : tagDto.getType());
        int i = tagMapper.insert(tag);
        if (i == 0) {
            return new Result(-1, "添加失败");
        }
        return new Result();
    }

    @Override
    public Result modifyTag(TagDto tagDto, HttpSession session) {
        String role = session.getAttribute(Constants.ROLE_SESSION_KEY) + "";
        if (!"1".equals(role)) {
            return new Result(-1, "你不是超级管理员，没有此操作的权限");
        }
        Tag tag = new Tag();
        tag.setId(tagDto.getId());
        tag.setName(tagDto.getName());
        tag.setType(tagDto.getType());
        int i = tagMapper.update(tag);
        if (i == 0) {
            return new Result(-1, "修改失败");
        }
        return new Result();
    }

    @Override
    public Result removeTag(Long id, HttpSession session) {
        String role = session.getAttribute(Constants.ROLE_SESSION_KEY) + "";
        if (!"1".equals(role)) {
            return new Result(-1, "你不是超级管理员，没有此操作的权限");
        }
        int i = tagMapper.delete(id);
        if (i == 0) {
            return new Result(-1, "删除失败");
        }
        return new Result();
    }
}
