package com.ruiyi.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruiyi.common.Constants;
import com.ruiyi.common.Result;
import com.ruiyi.domain.User;
import com.ruiyi.dto.UserDto;
import com.ruiyi.dto.UserSearchDto;
import com.ruiyi.mapper.UserMapper;
import com.ruiyi.service.UserService;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public Result findUsersByPage(Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<User> userList = userMapper.selectUsersByPage();
        PageInfo<User> pageInfo = new PageInfo<>(userList);
        Result result = new Result();
        result.setData(pageInfo.getList());
        result.setTotal(pageInfo.getTotal());
        return result;
    }

    @Override
    public Result saveUser(UserDto userDto) {
        // 1. 检查用户信息是否已存在
        int exist = userMapper.selectUsersIsExist(userDto);
        if (exist > 0) {
            return new Result(-1, "该客户信息已经存在");
        }
        // 2. 检查部门是否存在
        int deptExist = userMapper.selectDeptIsExist(userDto);
        if (deptExist == 0) {
            return new Result(-1, "所选部门不存在");
        }
        // 3. 插入数据
        int i = userMapper.insertUser(userDto);
        if (i == 0) {
            return new Result(-1, "添加失败");
        }
        return new Result();
    }

    @Override
    public Result removeManyUser(String id) {
        if (id == null || !id.matches("[1-9][0-9]*(,[1-9][0-9]*)*")) {
            return Result.DATA_FORMAT_ERROR;
        }
        int i = userMapper.deleteManyUser(id);
        if (i == 0) {
            return new Result(-1, "删除失败");
        }
        return new Result();
    }

    @Override
    public Result findUsersBySearch(UserSearchDto userSearchDto) {
        PageHelper.startPage(userSearchDto.getPageNum(), userSearchDto.getPageSize());
        List<User> userList = userMapper.selectUsersBySearch(userSearchDto);
        PageInfo<User> pageInfo = new PageInfo<>(userList);
        Result result = new Result();
        result.setData(pageInfo.getList());
        result.setTotal(pageInfo.getTotal());
        return result;
    }

    @Override
    public Result removeOneUser(Long id) {
        if (id == null || id <= 0) {
            return Result.DATA_FORMAT_ERROR;
        }
        int i = userMapper.deleteOneUser(id);
        if (i == 0) {
            return new Result(-1, "删除失败");
        }
        return new Result();
    }

    @Override
    public Result modifyUser(UserDto userDto) {
        if (userDto.getId() == null || userDto.getId() <= 0) {
            return Result.DATA_FORMAT_ERROR;
        }
        int i = userMapper.updateUser(userDto);
        if (i == 0) {
            return new Result(-1, "修改失败");
        }
        return new Result();
    }

    @Override
    public Result assignOwner(Long userId, Long ownerId, HttpSession session) {
        String role = session.getAttribute(Constants.ROLE_SESSION_KEY) + "";
        if (!"1".equals(role)) {
            return new Result(-1, "只有超级管理员才能分配客户");
        }
        if (userId == null || ownerId == null) {
            return Result.DATA_FORMAT_ERROR;
        }
        int i = userMapper.assignOwner(userId, ownerId);
        if (i == 0) {
            return new Result(-1, "分配失败");
        }
        return new Result();
    }

    @Override
    public Result batchAssignOwner(Long ownerId, String userIds, HttpSession session) {
        String role = session.getAttribute(Constants.ROLE_SESSION_KEY) + "";
        if (!"1".equals(role)) {
            return new Result(-1, "只有超级管理员才能分配客户");
        }
        if (ownerId == null || userIds == null || !userIds.matches("[1-9][0-9]*(,[1-9][0-9]*)*")) {
            return Result.DATA_FORMAT_ERROR;
        }
        int i = userMapper.batchAssignOwner(ownerId, userIds);
        if (i == 0) {
            return new Result(-1, "批量分配失败");
        }
        return new Result();
    }

    @Override
    public Result findPublicPoolUsers(Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<User> list = userMapper.selectPublicPoolUsers();
        PageInfo<User> pageInfo = new PageInfo<>(list);
        Result result = new Result();
        result.setData(pageInfo.getList());
        result.setTotal(pageInfo.getTotal());
        return result;
    }

    @Override
    public Result releaseToPool(Long userId, HttpSession session) {
        String role = session.getAttribute(Constants.ROLE_SESSION_KEY) + "";
        if (!"1".equals(role)) {
            return new Result(-1, "只有超级管理员才能释放客户");
        }
        int i = userMapper.releaseToPool(userId);
        if (i == 0) {
            return new Result(-1, "释放失败");
        }
        return new Result();
    }

    @Override
    public Result claimFromPool(Long userId, HttpSession session) {
        Object loginUserId = session.getAttribute(Constants.USER_SESSION_ID);
        if (loginUserId == null) {
            return new Result(-1, "请先登录");
        }
        Long ownerId = Long.parseLong(loginUserId + "");
        int i = userMapper.assignOwner(userId, ownerId);
        if (i == 0) {
            return new Result(-1, "领取失败");
        }
        return new Result();
    }

    @Override
    public Result checkDuplicate(String tel, String username) {
        Map<String, Object> data = new HashMap<>();
        if (tel != null && !tel.isEmpty()) {
            List<User> byPhone = userMapper.selectByPhone(tel);
            data.put("byPhone", byPhone);
        }
        if (username != null && !username.isEmpty()) {
            List<User> byName = userMapper.selectByUsername(username);
            data.put("byName", byName);
        }
        Result result = new Result();
        result.setData(data);
        return result;
    }

    @Override
    public Result importExcel(List<UserDto> userList, HttpSession session) {
        if (userList == null || userList.isEmpty()) {
            return new Result(-1, "导入数据为空");
        }
        int success = 0;
        int fail = 0;
        for (UserDto dto : userList) {
            try {
                if (dto.getUsername() != null && dto.getTel() != null) {
                    userMapper.insertUser(dto);
                    success++;
                } else {
                    fail++;
                }
            } catch (Exception e) {
                fail++;
            }
        }
        Result result = new Result();
        result.setData("成功导入" + success + "条, 失败" + fail + "条");
        return result;
    }

    @Override
    public void exportExcel(UserSearchDto searchDto, HttpServletResponse response) throws IOException {
        List<User> users = userMapper.selectAllUsers(searchDto);
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("客户列表");
        // 表头
        Row header = sheet.createRow(0);
        String[] headers = {"姓名", "生日", "性别", "电话", "职业", "薪资", "地址", "备注",
                            "部门", "来源", "等级", "邮箱", "跟进状态", "负责人"};
        for (int i = 0; i < headers.length; i++) {
            header.createCell(i).setCellValue(headers[i]);
        }
        // 数据行
        for (int i = 0; i < users.size(); i++) {
            Row row = sheet.createRow(i + 1);
            User u = users.get(i);
            row.createCell(0).setCellValue(u.getUsername() == null ? "" : u.getUsername());
            row.createCell(1).setCellValue(u.getBirthday() == null ? "" : u.getBirthday().toString());
            row.createCell(2).setCellValue("1".equals(u.getSex()) ? "男" : "女");
            row.createCell(3).setCellValue(u.getTel() == null ? "" : u.getTel());
            row.createCell(4).setCellValue(u.getProfession() == null ? "" : u.getProfession());
            row.createCell(5).setCellValue(u.getSal() == null ? 0 : u.getSal());
            row.createCell(6).setCellValue(u.getAddress() == null ? "" : u.getAddress());
            row.createCell(7).setCellValue(u.getRemark() == null ? "" : u.getRemark());
            row.createCell(8).setCellValue(u.getName() == null ? "" : u.getName());
            row.createCell(9).setCellValue(u.getSource() == null ? "" : u.getSource());
            row.createCell(10).setCellValue(u.getLevel() == null ? "" : u.getLevel());
            row.createCell(11).setCellValue(u.getEmail() == null ? "" : u.getEmail());
            row.createCell(12).setCellValue(u.getFollowStatus() == null ? "" : u.getFollowStatus());
            row.createCell(13).setCellValue(u.getOwnerName() == null ? "" : u.getOwnerName());
        }
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition",
                "attachment;filename=" + URLEncoder.encode("客户列表.xlsx", "UTF-8"));
        OutputStream os = response.getOutputStream();
        workbook.write(os);
        workbook.close();
        os.flush();
        os.close();
    }
}
