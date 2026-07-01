package com.ruiyi.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruiyi.common.Constants;
import com.ruiyi.common.Result;
import com.ruiyi.domain.Notification;
import com.ruiyi.mapper.NotificationMapper;
import com.ruiyi.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpSession;
import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationMapper notificationMapper;

    @Override
    public Result findMyNotifications(Integer pageNum, Integer pageSize, HttpSession session) {
        Object userId = session.getAttribute(Constants.USER_SESSION_ID);
        if (userId == null) return new Result(-1, "请先登录");
        PageHelper.startPage(pageNum, pageSize);
        List<Notification> list = notificationMapper.selectByUserId(Long.parseLong(userId + ""));
        PageInfo<Notification> pageInfo = new PageInfo<>(list);
        Result result = new Result();
        result.setData(pageInfo.getList());
        result.setTotal(pageInfo.getTotal());
        return result;
    }

    @Override
    public Result getUnreadCount(HttpSession session) {
        Object userId = session.getAttribute(Constants.USER_SESSION_ID);
        if (userId == null) return new Result();
        int count = notificationMapper.countUnread(Long.parseLong(userId + ""));
        Result result = new Result();
        result.setData(count);
        return result;
    }

    @Override
    public Result markAsRead(Long id) {
        notificationMapper.markAsRead(id);
        return new Result();
    }

    @Override
    public Result markAllAsRead(HttpSession session) {
        Object userId = session.getAttribute(Constants.USER_SESSION_ID);
        if (userId != null) {
            notificationMapper.markAllAsRead(Long.parseLong(userId + ""));
        }
        return new Result();
    }
}
