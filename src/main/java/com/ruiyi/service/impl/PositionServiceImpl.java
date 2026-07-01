package com.ruiyi.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruiyi.common.Constants;
import com.ruiyi.common.Result;
import com.ruiyi.domain.Position;
import com.ruiyi.dto.PositionDto;
import com.ruiyi.mapper.PositionMapper;
import com.ruiyi.service.PositionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpSession;
import java.util.List;

@Service
@Transactional
public class PositionServiceImpl implements PositionService {

    @Autowired
    private PositionMapper positionMapper;

    @Override
    public Result findPositionsByPage(Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Position> list = positionMapper.selectPositionsByPage();
        PageInfo<Position> pageInfo = new PageInfo<>(list);
        Result result = new Result();
        result.setData(pageInfo.getList());
        result.setTotal(pageInfo.getTotal());
        return result;
    }

    @Override
    public Result savePosition(PositionDto positionDto, HttpSession session) {
        String role = session.getAttribute(Constants.ROLE_SESSION_KEY) + "";
        if (!"1".equals(role)) {
            return new Result(-1, "你不是超级管理员，没有此操作的权限");
        }
        if (positionDto.getName() == null || positionDto.getDeptId() == null) {
            return Result.DATA_FORMAT_ERROR;
        }
        int n = positionMapper.selectPositionIsExist(positionDto);
        if (n > 0) {
            return new Result(-1, "该部门下已存在同名职位");
        }
        int i = positionMapper.insertPosition(positionDto);
        if (i == 0) {
            return new Result(-1, "添加失败");
        }
        return new Result();
    }

    @Override
    public Result modifyPosition(PositionDto positionDto, HttpSession session) {
        String role = session.getAttribute(Constants.ROLE_SESSION_KEY) + "";
        if (!"1".equals(role)) {
            return new Result(-1, "你不是超级管理员，没有此操作的权限");
        }
        int i = positionMapper.updatePosition(positionDto);
        if (i == 0) {
            return new Result(-1, "修改失败");
        }
        return new Result();
    }

    @Override
    public Result removePosition(Long id, HttpSession session) {
        String role = session.getAttribute(Constants.ROLE_SESSION_KEY) + "";
        if (!"1".equals(role)) {
            return new Result(-1, "你不是超级管理员，没有此操作的权限");
        }
        int i = positionMapper.deletePosition(id);
        if (i == 0) {
            return new Result(-1, "删除失败");
        }
        return new Result();
    }

    @Override
    public Result findAllPositions() {
        List<Position> list = positionMapper.selectPositionsByPage();
        Result result = new Result();
        result.setData(list);
        result.setTotal((long) list.size());
        return result;
    }
}
