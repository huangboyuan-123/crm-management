package com.ruiyi.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruiyi.common.Constants;
import com.ruiyi.common.Result;
import com.ruiyi.domain.Account;
import com.ruiyi.dto.AccountDto;
import com.ruiyi.mapper.AccountMapper;
import com.ruiyi.service.AccountService;
import com.ruiyi.utils.MD5Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpSession;
import java.util.List;

@Service
public class AccountServiceImpl implements AccountService {

    @Autowired
    private AccountMapper accountMapper;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Result login(String username, String pwd, String captcha, HttpSession session) {
        // 1. 参数校验
        if (username == null || pwd == null || username.trim().isEmpty() || pwd.trim().isEmpty()) {
            return new Result(-1, "用户名和密码不能为空");
        }
        // 2. 验证码校验
        if (captcha == null || captcha.trim().isEmpty()) {
            return new Result(-1, "请输入验证码");
        }
        String sessionCode = (String) session.getAttribute(Constants.CODE_SESSION_KEY);
        if (sessionCode == null) {
            return new Result(-1, "验证码已失效，请刷新后重试");
        }
        if (!captcha.equalsIgnoreCase(sessionCode)) {
            // 验证码错误后移除，防止暴力破解
            session.removeAttribute(Constants.CODE_SESSION_KEY);
            return new Result(-1, "验证码输入错误");
        }
        // 验证码使用后立即移除，防止重复使用
        session.removeAttribute(Constants.CODE_SESSION_KEY);
        // 3. 密码加密
        String encryptedPwd = MD5Util.finalMD5(pwd);
        // 4. 从数据库查询账号
        Account account = accountMapper.selectAccountByUsernameAndPwd(username, encryptedPwd);
        // 5. 判断结果
        if (account == null) {
            return new Result(-1, "用户名或密码错误");
        }
        if (account.getStatus() != 1) {
            return new Result(-1, "该账号已被禁用，请联系管理员");
        }
        // 6. 登录成功，写入 session
        session.setAttribute(Constants.USER_SESSION_KEY, account.getUsername());
        session.setAttribute(Constants.USER_SESSION_ID, account.getId());
        session.setAttribute(Constants.ROLE_SESSION_KEY, account.getRole());
        // 清除密码再返回给前端
        account.setPwd(null);
        Result result = new Result(200, "登录成功");
        result.setData(account);
        return result;
    }

    @Override
    public Result findAccountsByPage(Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum,pageSize);
        List<Account> accountList = accountMapper.selectAccountsByPage();
        PageInfo<Account> pageInfo = new PageInfo<>(accountList);
        Result result = new Result();
        result.setData(pageInfo.getList());
        result.setTotal(pageInfo.getTotal());
        return result;
    }

    @Override
    public Result modifyAccountStatus(Integer status, Long id,HttpSession session) {
        if(!(status == 0 || status == 1) || id <= 0){
            return Result.DATA_FORMAT_ERROR;
        }
        //判断此操作是否是超级管理员在执行
        String role = session.getAttribute(Constants.ROLE_SESSION_KEY) + "";
        if(!(role.equals("1"))){
            return new Result(-1,"你不是超级管理员，没有此操作权限");
        }
        int i = accountMapper.updateAccountStatus(status,id);
        if(i == 0){
            return new Result(-1,"修改失败!");
        }
        return new Result();
    }

    @Override
    public Result saveAccount(String username,HttpSession session) {
        //只有超级管理员才有添加的权限
        String role = session.getAttribute(Constants.ROLE_SESSION_KEY) + "";
        if(!"1".equals(role)){
            return new Result(-1,"你不是超级管理员，没有此操作的权限");
        }
        //判断账号数据格式是否正确
        if(username == null || !(username.matches("\\w{4,20}"))){
            return Result.DATA_FORMAT_ERROR;
        }
        //判断要添加的账号数据库表里面是否已经存在了
        int n = accountMapper.selectUserNameIsExist(username);
        if(n == 1){
            return new Result(-1,"此账号已经存在");
        }
        int j = accountMapper.insertAccount(username);
        if(j == 0){
            return new Result(-1,"添加失败");
        }
        return new Result();
    }

    @Override
    public Result removeAccountById(Long id,HttpSession session) {
        //只有超级管理员才有添加的权限
        String role = session.getAttribute(Constants.ROLE_SESSION_KEY) + "";
        if(!"1".equals(role)){
            return new Result(-1,"你不是超级管理员，没有此操作的权限");
        }
        //判断是否是超级管理员删除自己
        Object loginUserId = session.getAttribute(Constants.USER_SESSION_ID);
        if(id == Long.parseLong(loginUserId+"")){
            return new Result(-1,"超级管理员不能自己删除自己");
        }
        int i = accountMapper.deleteAccountById(id);
        if(i == 0){
            return new Result(-1,"删除失败");
        }
        return new Result();
    }

    @Override
    public Result modifyResetAccountPwd(Long id,HttpSession session) {
        //只有超级管理员才有添加的权限
        String role = session.getAttribute(Constants.ROLE_SESSION_KEY) + "";
        if(!"1".equals(role)){
            return new Result(-1,"你不是超级管理员，没有此操作的权限");
        }
        //判断是否是超级管理员
        Object loginUserId = session.getAttribute(Constants.USER_SESSION_ID);
        Long rootId = Long.parseLong(loginUserId + "");
        if(rootId == id){
            session.removeAttribute(Constants.USER_SESSION_KEY);
        }
        int i = accountMapper.updateAccount(id);
        if(i == 0){
            return new Result(-1,"密码重置失败");
        }
        return new Result();
    }

    @Override
    public Result modifyAccountPwd(String newPwd,HttpSession session) {
        if(newPwd == null || !(newPwd.matches("\\d{6}"))){
            return Result.DATA_FORMAT_ERROR;
        }
        String userId = session.getAttribute(Constants.USER_SESSION_ID) + "";
        //根据拿到的id,去获取旧密码
        String oldPwd = accountMapper.selectPwdById(userId);
        newPwd = MD5Util.finalMD5(newPwd);
        if(newPwd.equals(oldPwd)){
            return new Result(-1,"密码修改失败，新密码不能和旧密码一样");
        }
        int i = accountMapper.updateAccountPwd(newPwd,userId);
        if(i == 0){
            return new Result(-1,"修改失败");
        }
        session.removeAttribute(Constants.USER_SESSION_KEY);
        return new Result();
    }

    @Override
    public Result modifyAccountImgUrl(String imgUrl, HttpSession session) {
        String userId = session.getAttribute(Constants.USER_SESSION_ID) + "";
        int i = accountMapper.updateAccountImgUrl(imgUrl,Long.parseLong(userId));
        if(i == 0){
            return new Result(-1,"修改头像的后端代码出错");
        }
        return new Result();
    }

    @Override
    public Result modifyAccountRole(Integer role, Long id, HttpSession session) {
        if (!(role == 0 || role == 1) || id <= 0) {
            return Result.DATA_FORMAT_ERROR;
        }
        String currentRole = session.getAttribute(Constants.ROLE_SESSION_KEY) + "";
        if (!"1".equals(currentRole)) {
            return new Result(-1, "你不是超级管理员，没有此操作的权限");
        }
        // 不能修改自己的角色
        Object loginUserId = session.getAttribute(Constants.USER_SESSION_ID);
        if (id.equals(Long.parseLong(loginUserId + ""))) {
            return new Result(-1, "超级管理员不能修改自己的角色");
        }
        int i = accountMapper.updateAccountRole(role, id);
        if (i == 0) {
            return new Result(-1, "修改角色失败");
        }
        return new Result();
    }

    @Override
    public Result modifyAccountImgByAdmin(Long id, String imgUrl, HttpSession session) {
        if (id == null || id <= 0) {
            return Result.DATA_FORMAT_ERROR;
        }
        int i = accountMapper.updateAccountImgUrl(imgUrl, id);
        if (i == 0) {
            return new Result(-1, "修改头像失败");
        }
        return new Result();
    }

}
