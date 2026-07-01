package com.ruiyi.service;

import com.ruiyi.common.Result;
import com.ruiyi.dto.UserDto;
import com.ruiyi.dto.UserSearchDto;

import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

public interface UserService {

    //分页查询
    Result findUsersByPage(Integer pageNum,Integer pageSize);

    //添加客户信息
    Result saveUser(UserDto userDto);

    //批量删除
    Result removeManyUser(String id);

    //搜索查询
    Result findUsersBySearch(UserSearchDto userSearchDto);

    //单个删除
    Result removeOneUser(Long id);

    //修改
    Result modifyUser(UserDto userDto);

    //分配负责人
    Result assignOwner(Long userId, Long ownerId, HttpSession session);

    //批量分配
    Result batchAssignOwner(Long ownerId, String userIds, HttpSession session);

    //公海客户
    Result findPublicPoolUsers(Integer pageNum, Integer pageSize);

    //释放到公海
    Result releaseToPool(Long userId, HttpSession session);

    //领取公海客户
    Result claimFromPool(Long userId, HttpSession session);

    //查重
    Result checkDuplicate(String tel, String username);

    //Excel导入
    Result importExcel(List<UserDto> userList, HttpSession session);

    //Excel导出
    void exportExcel(UserSearchDto searchDto, HttpServletResponse response) throws IOException;
}
