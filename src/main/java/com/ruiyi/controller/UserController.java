package com.ruiyi.controller;

import com.ruiyi.annotation.RequireRole;
import com.ruiyi.common.Result;
import com.ruiyi.dto.UserDto;
import com.ruiyi.dto.UserSearchDto;
import com.ruiyi.mapper.UserMapper;
import com.ruiyi.service.UserService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserMapper userMapper;

    @RequestMapping("/getUsersByPage.do")
    public Result getUsersByPage(
            Integer pageNum,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize
    ) {
        return userService.findUsersByPage(pageNum, pageSize);
    }

    @PostMapping("/addUsers.do")
    public Result addUsers(@Valid UserDto userDto, BindingResult br) {
        if (br.hasErrors()) {
            return Result.DATA_FORMAT_ERROR;
        }
        return userService.saveUser(userDto);
    }

    @PostMapping("/cutManyUser.do")
    public Result cutManyUser(String id) {
        return userService.removeManyUser(id);
    }

    @PostMapping("/getUsersBySearch.do")
    public Result getUsersBySearch(UserSearchDto userSearchDto,
                                    @RequestParam(required = false, defaultValue = "1") Integer pageNum,
                                    @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        userSearchDto.setPageNum(pageNum);
        userSearchDto.setPageSize(pageSize);
        return userService.findUsersBySearch(userSearchDto);
    }

    @PostMapping("/cutOneUser.do")
    public Result cutOneUser(Long id) {
        return userService.removeOneUser(id);
    }

    @PostMapping("/editUser.do")
    public Result editUser(@Valid UserDto userDto, BindingResult br) {
        if (br.hasErrors()) {
            return Result.DATA_FORMAT_ERROR;
        }
        return userService.modifyUser(userDto);
    }

    // 分配负责人
    @PostMapping("/assignOwner.do")
    @RequireRole("1")
    public Result assignOwner(Long userId, Long ownerId, HttpSession session) {
        return userService.assignOwner(userId, ownerId, session);
    }

    // 批量分配
    @PostMapping("/batchAssignOwner.do")
    @RequireRole("1")
    public Result batchAssignOwner(Long ownerId, String userIds, HttpSession session) {
        return userService.batchAssignOwner(ownerId, userIds, session);
    }

    // 公海客户列表
    @RequestMapping("/getPublicPoolUsers.do")
    public Result getPublicPoolUsers(Integer pageNum,
                                      @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        return userService.findPublicPoolUsers(pageNum, pageSize);
    }

    // 释放到公海
    @PostMapping("/releaseToPool.do")
    @RequireRole("1")
    public Result releaseToPool(Long userId, HttpSession session) {
        return userService.releaseToPool(userId, session);
    }

    // 领取公海客户
    @PostMapping("/claimFromPool.do")
    public Result claimFromPool(Long userId, HttpSession session) {
        return userService.claimFromPool(userId, session);
    }

    // 查重
    @RequestMapping("/checkDuplicate.do")
    public Result checkDuplicate(String tel, String username) {
        return userService.checkDuplicate(tel, username);
    }

    // 获取客户标签
    @RequestMapping("/getUserTags.do")
    public Result getUserTags(Long userId) {
        Result result = new Result();
        result.setData(userMapper.selectTagsByUserId(userId));
        return result;
    }

    // 保存客户标签
    @PostMapping("/saveUserTags.do")
    public Result saveUserTags(Long userId, @RequestParam(required = false) String tagIds) {
        userMapper.deleteUserTags(userId);
        if (tagIds != null && !tagIds.isEmpty()) {
            String[] ids = tagIds.split(",");
            for (String id : ids) {
                if (id != null && !id.isEmpty()) {
                    userMapper.insertUserTag(userId, Long.parseLong(id));
                }
            }
        }
        return new Result();
    }

    // Excel导入
    @PostMapping("/importExcel.do")
    @RequireRole("1")
    public Result importExcel(@RequestParam("file") MultipartFile file, HttpSession session) {
        try {
            Workbook workbook = new XSSFWorkbook(file.getInputStream());
            Sheet sheet = workbook.getSheetAt(0);
            List<UserDto> list = new ArrayList<>();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                UserDto dto = new UserDto();
                dto.setUsername(getCellString(row.getCell(0)));
                try { dto.setBirthday(sdf.parse(getCellString(row.getCell(1)))); } catch (Exception e) {}
                String sexStr = getCellString(row.getCell(2));
                dto.setSex("男".equals(sexStr) ? "1" : "0");
                dto.setTel(getCellString(row.getCell(3)));
                dto.setProfession("1");
                try { dto.setSal(Double.parseDouble(getCellString(row.getCell(5)))); } catch (Exception e) { dto.setSal(0.0); }
                dto.setAddress(getCellString(row.getCell(6)));
                dto.setRemark(getCellString(row.getCell(7)));
                dto.setSource(getCellString(row.getCell(9)));
                dto.setLevel(getCellString(row.getCell(10)));
                dto.setEmail(getCellString(row.getCell(11)));
                // 如果有部门信息，尝试查找
                String deptName = getCellString(row.getCell(8));
                if (dto.getUsername() != null && !dto.getUsername().isEmpty()) {
                    list.add(dto);
                }
            }
            workbook.close();
            return userService.importExcel(list, session);
        } catch (Exception e) {
            return new Result(-1, "导入失败: " + e.getMessage());
        }
    }

    // Excel导出
    @RequestMapping("/exportExcel.do")
    public void exportExcel(UserSearchDto searchDto, HttpServletResponse response) throws IOException {
        userService.exportExcel(searchDto, response);
    }

    private String getCellString(Cell cell) {
        if (cell == null) return "";
        cell.setCellType(CellType.STRING);
        return cell.getStringCellValue();
    }
}
